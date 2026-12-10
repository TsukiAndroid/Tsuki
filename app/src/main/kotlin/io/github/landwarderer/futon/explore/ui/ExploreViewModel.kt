package io.github.landwarderer.futon.explore.ui

import androidx.collection.LongSet
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.model.MangaSourceInfo
import io.github.landwarderer.futon.core.model.isNovel
import io.github.landwarderer.futon.core.model.isNovelSource
import io.github.landwarderer.futon.core.os.AppShortcutManager
import io.github.landwarderer.futon.core.prefs.AppMode
import io.github.landwarderer.futon.core.prefs.AppSettings
import io.github.landwarderer.futon.core.prefs.UiInterface
import io.github.landwarderer.futon.core.prefs.observeAsFlow
import io.github.landwarderer.futon.core.prefs.observeAsStateFlow
import io.github.landwarderer.futon.core.ui.BaseViewModel
import io.github.landwarderer.futon.core.ui.util.ReversibleAction
import io.github.landwarderer.futon.core.util.ext.MutableEventFlow
import io.github.landwarderer.futon.core.util.ext.call
import io.github.landwarderer.futon.core.util.ext.combine
import io.github.landwarderer.futon.explore.data.MangaSourcesRepository
import io.github.landwarderer.futon.explore.domain.ExploreRepository
import io.github.landwarderer.futon.explore.ui.model.ExploreButtons
import io.github.landwarderer.futon.explore.ui.model.ExploreSourceGroupItem
import io.github.landwarderer.futon.explore.ui.model.MangaSourceItem
import io.github.landwarderer.futon.explore.ui.model.RecommendationsItem
import io.github.landwarderer.futon.list.ui.model.EmptyHint
import io.github.landwarderer.futon.list.ui.model.ListHeader
import io.github.landwarderer.futon.list.ui.model.ListModel
import io.github.landwarderer.futon.list.ui.model.LoadingState
import io.github.landwarderer.futon.list.ui.model.MangaCompactListModel
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaSource
import org.koitharu.kotatsu.parsers.util.runCatchingCancellable
import io.github.landwarderer.futon.suggestions.domain.SuggestionRepository
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
	private val settings: AppSettings,
	private val suggestionRepository: SuggestionRepository,
	private val exploreRepository: ExploreRepository,
	private val sourcesRepository: MangaSourcesRepository,
	private val shortcutManager: AppShortcutManager,
) : BaseViewModel() {

	val isGrid = settings.observeAsStateFlow(
		key = AppSettings.KEY_SOURCES_GRID,
		scope = viewModelScope + Dispatchers.IO,
		valueProducer = { isSourcesGridMode },
	)

	val isAllSourcesEnabled = settings.observeAsStateFlow(
		scope = viewModelScope + Dispatchers.IO,
		key = AppSettings.KEY_SOURCES_ENABLED_ALL,
		valueProducer = { isAllSourcesEnabled },
	)

	val appMode = settings.observeAsStateFlow(
		scope = viewModelScope + Dispatchers.IO,
		key = AppSettings.KEY_APP_MODE,
		valueProducer = { appMode },
	)

	private val isSuggestionsEnabled = settings.observeAsFlow(
		key = AppSettings.KEY_SUGGESTIONS,
		valueProducer = { isSuggestionsEnabled },
	)

	val onOpenManga = MutableEventFlow<Manga>()
	val onActionDone = MutableEventFlow<ReversibleAction>()
	val onShowSuggestionsTip = MutableEventFlow<Unit>()
	private val isRandomLoading = MutableStateFlow(false)

	val content: StateFlow<List<ListModel>> = isLoading.flatMapLatest { loading ->
		if (loading) {
			flowOf(getLoadingStateList())
		} else {
			createContentFlow()
		}
	}.stateIn(viewModelScope + Dispatchers.IO, SharingStarted.Eagerly, getLoadingStateList())

	init {
		launchJob(Dispatchers.IO) {
			if (!settings.isSuggestionsEnabled && settings.isTipEnabled(TIP_SUGGESTIONS)) {
				onShowSuggestionsTip.call(Unit)
			}
		}
	}

	fun openRandom() {
		if (isRandomLoading.value) {
			return
		}
		launchJob(Dispatchers.IO) {
			isRandomLoading.value = true
			try {
				val manga = exploreRepository.findRandomManga(tagsLimit = 8)
				onOpenManga.call(manga)
			} finally {
				isRandomLoading.value = false
			}
		}
	}

	fun disableSources(sources: Collection<MangaSource>) {
		launchJob(Dispatchers.IO) {
			val rollback = sourcesRepository.setSourcesEnabled(sources, isEnabled = false)
			val message = if (sources.size == 1) R.string.source_disabled else R.string.sources_disabled
			onActionDone.call(ReversibleAction(message, rollback))
		}
	}

	fun requestPinShortcut(source: MangaSource) {
		launchLoadingJob(Dispatchers.IO) {
			shortcutManager.requestPinShortcut(source)
		}
	}

	fun setSourcesPinned(sources: Collection<MangaSource>, isPinned: Boolean) {
		launchJob(Dispatchers.IO) {
			sourcesRepository.setIsPinned(sources, isPinned)
			val message = if (sources.size == 1) {
				if (isPinned) R.string.source_pinned else R.string.source_unpinned
			} else {
				if (isPinned) R.string.sources_pinned else R.string.sources_unpinned
			}
			onActionDone.call(ReversibleAction(message, null))
		}
	}

	fun respondSuggestionTip(isAccepted: Boolean) {
		settings.isSuggestionsEnabled = isAccepted
		settings.closeTip(TIP_SUGGESTIONS)
	}

	fun sourcesSnapshot(ids: LongSet): List<MangaSourceInfo> {
		return content.value.mapNotNull {
			(it as? MangaSourceItem)?.takeIf { x -> x.id in ids }?.source
		}
	}

	private fun createContentFlow() = combine(
		sourcesRepository.observeEnabledSources(),
		getSuggestionFlow(),
		isGrid,
		isRandomLoading,
		isAllSourcesEnabled,
		sourcesRepository.observeHasNewSourcesForBadge(),
		appMode,
	) { content, suggestions, grid, randomLoading, allSourcesEnabled, newSources, mode ->
		val isNovel = mode.isNovel
		val filteredSources = content.filter { it.mangaSource.isNovelSource == isNovel }
		val filteredSuggestions = suggestions.filter { it.isNovel == isNovel }
		buildList(filteredSources, filteredSuggestions, grid, randomLoading, allSourcesEnabled, newSources)
	}.withErrorHandling()

	private fun buildList(
		sources: List<MangaSourceInfo>,
		recommendation: List<Manga>,
		isGrid: Boolean,
		randomLoading: Boolean,
		allSourcesEnabled: Boolean,
		hasNewSources: Boolean,
	): List<ListModel> {
		val pluginSources = sources.filter {
			it.mangaSource is io.github.landwarderer.futon.plugins.domain.PluginMangaSource
		}
		val regularSources = sources.filter {
			it.mangaSource !is io.github.landwarderer.futon.plugins.domain.PluginMangaSource
		}
		val result = ArrayList<ListModel>(sources.size + 6)
		val isMoonlight = settings.uiInterface == UiInterface.MOONLIGHT

		if (isMoonlight) {
			if (recommendation.isNotEmpty()) {
				result += RecommendationsItem(recommendation.toRecommendationList())
			}
			result += ExploreButtons(randomLoading)
			if (regularSources.isNotEmpty() || pluginSources.isNotEmpty()) {
				result += ListHeader(
					textRes = R.string.moonlight_discover_sources,
					buttonTextRes = if (allSourcesEnabled) R.string.manage else R.string.catalog,
					badge = if (!allSourcesEnabled && hasNewSources) "" else null,
				)
			}
			// Keep two familiar, real sources visible. Everything else stays available
			// through compact grouped destinations instead of flooding the screen.
			val featuredSources = regularSources.sortedWith(
				compareBy<MangaSourceInfo> {
					when {
						it.name.contains("mangadex", ignoreCase = true) -> 0
						it.name.contains("mangafire", ignoreCase = true) -> 1
						else -> 2
					}
				}.thenBy { it.name },
			).take(2)
			featuredSources.mapTo(result) { MangaSourceItem(it, true) }
			val remainingSources = regularSources.size - featuredSources.size
			result += ExploreSourceGroupItem(
				titleRes = R.string.browser_sources,
				summary = "Manage browser sources",
				iconRes = R.drawable.ic_browser_source,
				actionId = R.id.button_browser_sources,
			)
			result += ExploreSourceGroupItem(
				titleRes = R.string.plugin_sources,
				summary = "${pluginSources.size} enabled",
				iconRes = R.drawable.ic_manga_source,
				actionId = R.id.button_plugins,
			)
			result += ExploreSourceGroupItem(
				titleRes = R.string.ext_extensions,
				summary = "Keiyoushi Extensions",
				iconRes = R.drawable.ic_web,
				actionId = R.id.button_extensions,
			)
			if (remainingSources > 0) {
				result += ExploreSourceGroupItem(
					titleRes = R.string.moonlight_more_sources,
					summary = "Browse built-in sources",
					iconRes = R.drawable.ic_web,
					actionId = R.id.button_more_sources,
				)
			}
			if (regularSources.isEmpty() && pluginSources.isEmpty()) {
				result += EmptyHint(
					icon = R.drawable.ic_empty_common,
					textPrimary = R.string.no_manga_sources,
					textSecondary = R.string.no_manga_sources_text,
					actionStringRes = R.string.catalog,
				)
			}
		} else {
			result += ExploreButtons(randomLoading)
			if (recommendation.isNotEmpty()) {
				result += ListHeader(R.string.suggestions, R.string.more, R.id.nav_suggestions)
				result += RecommendationsItem(recommendation.toRecommendationList())
			}
			if (regularSources.isNotEmpty()) {
				result += ListHeader(
					textRes = R.string.remote_sources,
					buttonTextRes = if (allSourcesEnabled) R.string.manage else R.string.catalog,
					badge = if (!allSourcesEnabled && hasNewSources) "" else null,
				)
				regularSources.mapTo(result) { MangaSourceItem(it, isGrid) }
			} else if (pluginSources.isEmpty()) {
				result += EmptyHint(
					icon = R.drawable.ic_empty_common,
					textPrimary = R.string.no_manga_sources,
					textSecondary = R.string.no_manga_sources_text,
					actionStringRes = R.string.catalog,
				)
			}
			if (pluginSources.isNotEmpty()) {
				result += ListHeader(
					textRes = R.string.plugin_sources,
					buttonTextRes = R.string.manage_plugins,
					payload = R.string.manage_plugins,
				)
				pluginSources.mapTo(result) { MangaSourceItem(it, isGrid) }
			}
		}
		return result
	}

	private fun getLoadingStateList() = listOf(
		ExploreButtons(isRandomLoading.value),
		LoadingState,
	)

	private fun getSuggestionFlow() = isSuggestionsEnabled.mapLatest { isEnabled ->
		if (isEnabled) {
			runCatchingCancellable {
				suggestionRepository.getRandomList(SUGGESTIONS_COUNT)
			}.getOrDefault(emptyList())
		} else {
			emptyList()
		}
	}

	private fun List<Manga>.toRecommendationList() = map { manga ->
		MangaCompactListModel(
			manga = manga,
			override = null,
			subtitle = manga.tags.joinToString { it.title },
			counter = 0,
		)
	}

	companion object {

		private const val TIP_SUGGESTIONS = "suggestions"
		private const val SUGGESTIONS_COUNT = 8
	}
}
