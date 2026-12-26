package io.github.landwarderer.futon.explore.ui

import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.view.ActionMode
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.exceptions.resolve.SnackbarErrorObserver
import io.github.landwarderer.futon.core.prefs.AppSettings
import io.github.landwarderer.futon.core.prefs.UiInterface
import io.github.landwarderer.futon.explore.ui.model.RecommendationsItem
import io.github.landwarderer.futon.main.ui.BackgroundOwner
import javax.inject.Inject
import io.github.landwarderer.futon.core.model.LocalMangaSource
import io.github.landwarderer.futon.core.model.LocalNovelSource
import io.github.landwarderer.futon.core.nav.router
import io.github.landwarderer.futon.core.parser.external.ExternalMangaSource
import io.github.landwarderer.futon.core.ui.BaseFragment
import io.github.landwarderer.futon.core.ui.dialog.BigButtonsAlertDialog
import io.github.landwarderer.futon.core.ui.list.ListSelectionController
import io.github.landwarderer.futon.core.ui.list.OnListItemClickListener
import io.github.landwarderer.futon.core.ui.util.RecyclerViewOwner
import io.github.landwarderer.futon.core.ui.util.ReversibleActionObserver
import io.github.landwarderer.futon.core.ui.util.SpanSizeResolver
import io.github.landwarderer.futon.core.util.ext.addMenuProvider
import io.github.landwarderer.futon.core.util.ext.consumeAllSystemBarsInsets
import io.github.landwarderer.futon.core.util.ext.findAppCompatDelegate
import io.github.landwarderer.futon.core.util.ext.observe
import io.github.landwarderer.futon.core.util.ext.observeEvent
import io.github.landwarderer.futon.core.util.ext.systemBarsInsets
import io.github.landwarderer.futon.databinding.FragmentExploreBinding
import io.github.landwarderer.futon.explore.ui.adapter.ExploreAdapter
import io.github.landwarderer.futon.explore.ui.adapter.ExploreListEventListener
import io.github.landwarderer.futon.explore.ui.model.MangaSourceItem
import io.github.landwarderer.futon.list.ui.adapter.TypedListSpacingDecoration
import io.github.landwarderer.futon.list.ui.model.ListHeader
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.ParserMangaSource
import io.github.landwarderer.futon.customsource.domain.CustomMangaSource
import io.github.landwarderer.futon.customsource.data.CustomSourcesRepository
import io.github.landwarderer.futon.browsersource.ui.BrowserSourceActivity
import io.github.landwarderer.futon.customsource.domain.CustomSourceType
import io.github.landwarderer.futon.customsource.ui.visualpicker.VisualRuleBuilderActivity
import io.github.landwarderer.futon.core.network.ConnectionWarmer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ExploreFragment :
        BaseFragment<FragmentExploreBinding>(),
        RecyclerViewOwner,
        ExploreListEventListener,
        OnListItemClickListener<MangaSourceItem>, ListSelectionController.Callback {

        @Inject
        lateinit var settings: AppSettings

        @Inject
        lateinit var connectionWarmer: ConnectionWarmer

        @Inject
        lateinit var customSourcesRepository: CustomSourcesRepository

        private val viewModel by viewModels<ExploreViewModel>()
        private var exploreAdapter: ExploreAdapter? = null
        private var sourceSelectionController: ListSelectionController? = null
        private var lastBgUrl: String? = null

        override val recyclerView: RecyclerView?
                get() = viewBinding?.recyclerView

        override fun onCreateViewBinding(inflater: LayoutInflater, container: ViewGroup?): FragmentExploreBinding {
                return FragmentExploreBinding.inflate(inflater, container, false)
        }

        override fun onViewBindingCreated(binding: FragmentExploreBinding, savedInstanceState: Bundle?) {
                super.onViewBindingCreated(binding, savedInstanceState)
                val isMoonlight = settings.uiInterface == UiInterface.MOONLIGHT
                exploreAdapter = ExploreAdapter(
                        listener = this,
                        clickListener = this,
                        mangaClickListener = OnListItemClickListener { manga, _ -> router.openDetails(manga) },
                        isGlassyButtons = settings.isGlassyExploreButtons,
                        isThemeAdaptiveButtons = settings.isThemeAdaptiveExploreButtons,
                        isThemeAdaptiveButtonContent = settings.isThemeAdaptiveExploreButtonContent,
                        isTransparentButtons = settings.isTransparentExploreButtons,
                        isMoonlight = isMoonlight,
                )
                sourceSelectionController = ListSelectionController(
                        appCompatDelegate = checkNotNull(findAppCompatDelegate()),
                        decoration = SourceSelectionDecoration(binding.root.context),
                        registryOwner = this,
                        callback = this,
                )
                with(binding.recyclerView) {
                        adapter = exploreAdapter
                        setHasFixedSize(true)
                        val sourceGridWidth = if (isMoonlight) R.dimen.moonlight_explore_grid_width else R.dimen.explore_grid_width
                        SpanSizeResolver(this, resources.getDimensionPixelSize(sourceGridWidth)).attach()
                        addItemDecoration(TypedListSpacingDecoration(context, false))
                        checkNotNull(sourceSelectionController).attachToRecyclerView(this)
                }
                addMenuProvider(ExploreMenuProvider(router, childFragmentManager) { showLanguageFilterDialog() })
                viewModel.content.observe(viewLifecycleOwner, checkNotNull(exploreAdapter))
                viewModel.onError.observeEvent(viewLifecycleOwner, SnackbarErrorObserver(binding.recyclerView, this))
                viewModel.onOpenManga.observeEvent(viewLifecycleOwner, ::onOpenManga)
                viewModel.onActionDone.observeEvent(viewLifecycleOwner, ReversibleActionObserver(binding.recyclerView))
                viewModel.isGrid.observe(viewLifecycleOwner, ::onGridModeChanged)
                viewModel.onShowSuggestionsTip.observeEvent(viewLifecycleOwner) {
                        showSuggestionsTip()
                }
                if (settings.isExploreBackgroundEnabled) {
                        setupBackgroundImage()
                }
                if (isMoonlight) {
                        viewLifecycleOwner.lifecycleScope.launch {
                                repeatOnLifecycle(Lifecycle.State.RESUMED) {
                                        while (true) {
                                                delay(settings.homeBannerRotationIntervalSeconds * 1_000L)
                                                if (isHidden) continue
                                                val recycler = viewBinding?.recyclerView ?: continue
                                                var pager: ViewPager2? = null
                                                for (index in 0 until recycler.childCount) {
                                                        pager = recycler.getChildAt(index).findViewById<ViewPager2>(R.id.pager)
                                                        if (pager != null) break
                                                }
                                                val activePager = pager ?: continue
                                                val count = activePager.adapter?.itemCount ?: 0
                                                if (count > 1 && activePager.scrollState == ViewPager2.SCROLL_STATE_IDLE) {
                                                        activePager.setCurrentItem((activePager.currentItem + 1) % count, true)
                                                }
                                        }
                                }
                        }
                }
        }

        private fun setupBackgroundImage() {
                viewModel.content.observe(viewLifecycleOwner) { items ->
                        val url = items.filterIsInstance<RecommendationsItem>()
                                .firstOrNull()
                                ?.manga
                                ?.mapNotNull { it.coverUrl }
                                ?.randomOrNull()
                        if (url != null && url != lastBgUrl) {
                                lastBgUrl = url
                                (activity as? BackgroundOwner)?.setActivityBackground(url)
                        }
                }
        }

        override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
                val barsInsets = insets.systemBarsInsets
                val basePadding = v.resources.getDimensionPixelOffset(R.dimen.list_spacing_normal)
                viewBinding?.recyclerView?.setPadding(
                        /* left = */ barsInsets.left + basePadding,
                        /* top = */ if (settings.uiInterface == UiInterface.MOONLIGHT) basePadding / 2 else basePadding,
                        /* right = */ barsInsets.right + basePadding,
                        /* bottom = */ barsInsets.bottom + basePadding,
                )
                return insets.consumeAllSystemBarsInsets()
        }

        override fun onDestroyView() {
                super.onDestroyView()
                sourceSelectionController = null
                exploreAdapter = null
                lastBgUrl = null
        }

        override fun onListHeaderClick(item: ListHeader, view: View) {
                when {
                        item.payload == R.id.nav_suggestions -> router.openSuggestions()
                        // "Plugin Sources" section header — opens the plugin manager screen
                        item.payload == R.string.manage_plugins -> router.openManagePlugins()
                        viewModel.isAllSourcesEnabled.value -> router.openManageSources()
                        else -> router.openSourcesCatalog()
                }
        }

        override fun onClick(v: View) {
                when (v.id) {
                        R.id.button_local -> router.openList(
                                if (viewModel.appMode.value.isNovel) LocalNovelSource else LocalMangaSource,
                                null,
                                null,
                        )
                        R.id.button_bookmarks -> router.openBookmarks()
                        R.id.button_more -> router.openSuggestions()
                        R.id.button_downloads -> router.openDownloads()
                        R.id.button_random -> viewModel.openRandom()
                        R.id.button_more_sources -> router.openManageSources()
                }
        }

        override fun onItemClick(item: MangaSourceItem, view: View) {
                if (sourceSelectionController?.onItemClick(item.id) == true) {
                        return
                }
                val mangaSource = item.source.mangaSource
                // A saved custom source can be reconstructed as an anonymous MangaSource
                // when its repository instance was not ready during deserialization.
                // Resolve it by its stable CUSTOM_<id> name before choosing the destination.
                val customSource = (mangaSource as? CustomMangaSource)?.source
                        ?: CustomMangaSource.extractId(mangaSource.name)?.let(customSourcesRepository::findById)
                if (customSource?.type == CustomSourceType.BROWSER_SOURCE) {
                        // DNS + TLS warm-up in parallel with the activity transition, so by
                        // the time BrowserSourceActivity's WebView calls loadUrl() the
                        // connection to this host is already established.
                        connectionWarmer.warm(customSource.cleanBaseUrl, viewLifecycleOwner.lifecycleScope)
                        val intent = BrowserSourceActivity.createIntent(
                                requireContext(),
                                customSource.id,
                                customSource.displayName,
                                customSource.cleanBaseUrl,
                        )
                        startActivity(intent)
                        return
                }
                if (customSource?.type == CustomSourceType.WEBVIEW) {
                        router.openBrowser(
                                customSource.cleanBaseUrl,
                                CustomMangaSource(customSource),
                                customSource.displayName,
                        )
                        return
                }
                router.openList(item.source, null, null)
        }

        override fun onItemLongClick(item: MangaSourceItem, view: View): Boolean {
                return sourceSelectionController?.onItemLongClick(view, item.id) == true
        }

        override fun onItemContextClick(item: MangaSourceItem, view: View): Boolean {
                return sourceSelectionController?.onItemContextClick(view, item.id) == true
        }

        override fun onRetryClick(error: Throwable) = Unit

        override fun onEmptyActionClick() = router.openSourcesCatalog()

        override fun onSelectionChanged(controller: ListSelectionController, count: Int) {
                viewBinding?.recyclerView?.invalidateItemDecorations()
        }

        override fun onCreateActionMode(
                controller: ListSelectionController,
                menuInflater: MenuInflater,
                menu: Menu
        ): Boolean {
                menuInflater.inflate(R.menu.mode_source, menu)
                return true
        }

        override fun onPrepareActionMode(controller: ListSelectionController, mode: ActionMode?, menu: Menu): Boolean {
                val selectedSources = viewModel.sourcesSnapshot(controller.peekCheckedIds())
                val isSingleSelection = selectedSources.size == 1
                menu.findItem(R.id.action_settings).isVisible = isSingleSelection
                menu.findItem(R.id.action_shortcut).isVisible = isSingleSelection
                menu.findItem(R.id.action_pin).isVisible = selectedSources.all { !it.isPinned }
                menu.findItem(R.id.action_unpin).isVisible = selectedSources.all { it.isPinned }
                menu.findItem(R.id.action_disable)?.isVisible = !viewModel.isAllSourcesEnabled.value &&
                        selectedSources.all { it.mangaSource is ParserMangaSource }
                menu.findItem(R.id.action_delete)?.isVisible = selectedSources.all { it.mangaSource is ExternalMangaSource }
                menu.findItem(R.id.action_fix_visually)?.isVisible = isSingleSelection &&
                        selectedSources.any { (it.mangaSource as? CustomMangaSource)?.source?.type == CustomSourceType.CUSTOM_TEMPLATE }
                return super.onPrepareActionMode(controller, mode, menu)
        }

        override fun onActionItemClicked(controller: ListSelectionController, mode: ActionMode?, item: MenuItem): Boolean {
                val selectedSources = viewModel.sourcesSnapshot(controller.peekCheckedIds())
                if (selectedSources.isEmpty()) {
                        return false
                }
                when (item.itemId) {
                        R.id.action_settings -> {
                                val source = selectedSources.singleOrNull() ?: return false
                                router.openSourceSettings(source)
                                mode?.finish()
                        }

                        R.id.action_disable -> {
                                viewModel.disableSources(selectedSources)
                                mode?.finish()
                        }

                        R.id.action_delete -> {
                                selectedSources.forEach {
                                        (it.mangaSource as? ExternalMangaSource)?.let { uninstallExternalSource(it) }
                                }
                                mode?.finish()
                        }

                        R.id.action_shortcut -> {
                                val source = selectedSources.singleOrNull() ?: return false
                                viewModel.requestPinShortcut(source)
                                mode?.finish()
                        }

                        R.id.action_pin -> {
                                viewModel.setSourcesPinned(selectedSources, isPinned = true)
                                mode?.finish()
                        }

                        R.id.action_unpin -> {
                                viewModel.setSourcesPinned(selectedSources, isPinned = false)
                                mode?.finish()
                        }

                        R.id.action_fix_visually -> {
                                val source = selectedSources.singleOrNull() ?: return false
                                val customSource = (source.mangaSource as? CustomMangaSource)?.source ?: return false
                                startActivity(
                                        VisualRuleBuilderActivity.createIntentForFix(
                                                requireContext(),
                                                customSource.cleanBaseUrl,
                                                customSource.displayName,
                                                emptyMap(),
                                        )
                                )
                                mode?.finish()
                        }

                        else -> return false
                }
                return true
        }

        private fun onOpenManga(manga: Manga) {
                router.openDetails(manga)
        }

        private fun onGridModeChanged(isGrid: Boolean) {
                requireViewBinding().recyclerView.layoutManager = if (isGrid) {
                        GridLayoutManager(requireContext(), if (settings.uiInterface == UiInterface.MOONLIGHT) 2 else 4).also { lm ->
                                lm.spanSizeLookup = ExploreGridSpanSizeLookup(checkNotNull(exploreAdapter), lm)
                        }
                } else {
                        LinearLayoutManager(requireContext())
                }
        }

        private fun showSuggestionsTip() {
                val listener = DialogInterface.OnClickListener { _, which ->
                        viewModel.respondSuggestionTip(which == DialogInterface.BUTTON_POSITIVE)
                }
                BigButtonsAlertDialog.Builder(requireContext())
                        .setIcon(R.drawable.ic_suggestion)
                        .setTitle(R.string.suggestions_enable_prompt)
                        .setPositiveButton(R.string.enable, listener)
                        .setNegativeButton(R.string.no_thanks, listener)
                        .create()
                        .show()
        }

        private fun uninstallExternalSource(source: ExternalMangaSource) {
                val uri = Uri.fromParts("package", source.packageName, null)
                val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Intent.ACTION_DELETE
                } else {
                        @Suppress("DEPRECATION")
                        Intent.ACTION_UNINSTALL_PACKAGE
                }
                context?.startActivity(Intent(action, uri))
        }

        private fun showLanguageFilterDialog() {
                val allLocales = io.github.landwarderer.futon.core.parser.AppParsers.bundle.sources
                        .map { it.locale }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .sortedWith(compareBy {
                                java.util.Locale.forLanguageTag(it).getDisplayName(java.util.Locale.getDefault()).lowercase()
                        })
                val displayNames = allLocales.map { tag ->
                        java.util.Locale.forLanguageTag(tag)
                                .getDisplayName(java.util.Locale.getDefault())
                                .replaceFirstChar { c -> c.uppercaseChar() }
                }.toTypedArray()
                val currentFilter = settings.sourcesLanguageFilter
                val checked = BooleanArray(allLocales.size) { i -> allLocales[i] in currentFilter }
                val selection = mutableSetOf<String>().also { it.addAll(currentFilter) }
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle(R.string.filter_languages_title)
                        .setMultiChoiceItems(displayNames, checked) { _, which, isChecked ->
                                if (isChecked) selection.add(allLocales[which]) else selection.remove(allLocales[which])
                        }
                        .setNeutralButton(R.string.show_all_languages) { _, _ ->
                                settings.sourcesLanguageFilter = emptySet()
                        }
                        .setPositiveButton(R.string.save) { _, _ ->
                                settings.sourcesLanguageFilter = selection
                        }
                        .setNegativeButton(R.string.cancel, null)
                        .show()
        }

}
