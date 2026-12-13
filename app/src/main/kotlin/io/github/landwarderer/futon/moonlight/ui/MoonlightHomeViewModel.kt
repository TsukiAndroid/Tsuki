package io.github.landwarderer.futon.moonlight.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.landwarderer.futon.achievements.domain.Achievement
import io.github.landwarderer.futon.achievements.domain.AchievementsRepository
import io.github.landwarderer.futon.favourites.domain.FavouritesRepository
import io.github.landwarderer.futon.history.data.HistoryRepository
import io.github.landwarderer.futon.history.domain.model.MangaWithHistory
import io.github.landwarderer.futon.list.domain.ListFilterOption
import io.github.landwarderer.futon.list.domain.ListSortOrder
import io.github.landwarderer.futon.suggestions.domain.SuggestionRepository
import io.github.landwarderer.futon.tracker.domain.TrackingRepository
import io.github.landwarderer.futon.tracker.domain.model.MangaTracking
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn
import org.koitharu.kotatsu.parsers.model.Manga
import javax.inject.Inject

/**
 * Data for the Moonlight Home screen. Everything comes from local databases
 * (history, library, tracker, suggestions), so Home works offline.
 */
@HiltViewModel
class MoonlightHomeViewModel @Inject constructor(
    historyRepository: HistoryRepository,
    trackingRepository: TrackingRepository,
    suggestionRepository: SuggestionRepository,
    favouritesRepository: FavouritesRepository,
    private val achievementsRepository: AchievementsRepository,
) : ViewModel() {

    private val _pendingAchievements = MutableStateFlow<List<Achievement>>(emptyList())

    /** Achievements unlocked since the last time Home showed a notice. */
    val pendingAchievements: StateFlow<List<Achievement>> = _pendingAchievements

    private var lastAchievementCheck = 0L

    init {
        checkAchievements()
    }

    /** Cheap and throttled: looks for newly unlocked achievements in the background. */
    fun checkAchievements() {
        val now = System.currentTimeMillis()
        if (now - lastAchievementCheck < ACHIEVEMENT_CHECK_INTERVAL_MS) return
        lastAchievementCheck = now
        viewModelScope.launch {
            val fresh = runCatching { achievementsRepository.checkUnlocks() }.getOrDefault(emptyList())
            if (fresh.isNotEmpty()) _pendingAchievements.value = _pendingAchievements.value + fresh
        }
    }

    fun consumeAchievements() {
        _pendingAchievements.value = emptyList()
    }

    /** Hero banner: the last few manga you read, with progress. */
    val continueItems: StateFlow<List<MangaWithHistory>> = historyRepository
        .observeAllWithHistory(ListSortOrder.LAST_READ, emptySet<ListFilterOption>(), BANNER_LIMIT)
        .share(emptyList())

    /** Library manga that have new chapters. */
    val updatedManga: StateFlow<List<MangaTracking>> = trackingRepository
        .observeUpdatedManga(SHELF_LIMIT, emptySet<ListFilterOption>())
        .share(emptyList())

    /** Personalised suggestions. */
    val suggestions: StateFlow<List<Manga>> = suggestionRepository
        .observeAll(SHELF_LIMIT, emptySet<ListFilterOption>())
        .share(emptyList())

    /** Most recently added library manga. */
    val library: StateFlow<List<Manga>> = favouritesRepository
        .observeAll(ListSortOrder.NEWEST, emptySet<ListFilterOption>(), SHELF_LIMIT)
        .share(emptyList())

    private fun <T> Flow<T>.share(initial: T): StateFlow<T> = this
        .catch { }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

    private companion object {
        const val BANNER_LIMIT = 5
        const val SHELF_LIMIT = 12
        const val ACHIEVEMENT_CHECK_INTERVAL_MS = 30_000L
    }
}
