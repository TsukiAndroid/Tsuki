package io.github.landwarderer.futon.moonlight.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.landwarderer.futon.history.data.HistoryRepository
import io.github.landwarderer.futon.history.domain.model.MangaWithHistory
import io.github.landwarderer.futon.list.domain.ListFilterOption
import io.github.landwarderer.futon.list.domain.ListSortOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Feeds the home banner pager: the last few manga you read, most recent first,
 * together with their reading progress. Everything comes from the local
 * history database, so it works offline.
 */
@HiltViewModel
class MoonlightHomeViewModel @Inject constructor(
    historyRepository: HistoryRepository,
) : ViewModel() {

    val continueItems: StateFlow<List<MangaWithHistory>> = historyRepository
        .observeAllWithHistory(ListSortOrder.LAST_READ, emptySet<ListFilterOption>(), BANNER_LIMIT)
        .catch { emit(emptyList()) }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private companion object {
        const val BANNER_LIMIT = 5
    }
}
