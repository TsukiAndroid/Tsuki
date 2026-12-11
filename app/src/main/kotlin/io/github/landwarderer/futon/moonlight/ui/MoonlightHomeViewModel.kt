package io.github.landwarderer.futon.moonlight.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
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
) : ViewModel() {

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
    }
}
