package io.github.space4414.tsuki.main.ui

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus
import io.github.space4414.tsuki.core.exceptions.EmptyHistoryException
import io.github.space4414.tsuki.core.db.MangaDatabase
import io.github.space4414.tsuki.core.github.AppUpdateRepository
import io.github.space4414.tsuki.core.prefs.AppMode
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.prefs.observeAsFlow
import io.github.space4414.tsuki.core.prefs.observeAsStateFlow
import io.github.space4414.tsuki.core.ui.BaseViewModel
import io.github.space4414.tsuki.core.util.ext.MutableEventFlow
import io.github.space4414.tsuki.core.util.ext.call
import io.github.space4414.tsuki.explore.data.MangaSourcesRepository
import io.github.space4414.tsuki.history.data.HistoryRepository
import io.github.space4414.tsuki.main.domain.ReadingResumeEnabledUseCase
import org.koitharu.kotatsu.parsers.model.Manga
import io.github.space4414.tsuki.tracker.domain.TrackingRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
        private val historyRepository: HistoryRepository,
        private val appUpdateRepository: AppUpdateRepository,
        private val database: MangaDatabase,
        trackingRepository: TrackingRepository,
        private val settings: AppSettings,
        readingResumeEnabledUseCase: ReadingResumeEnabledUseCase,
        private val sourcesRepository: MangaSourcesRepository,
) : BaseViewModel() {

        val onOpenReader = MutableEventFlow<Manga>()
        val onFirstStart = MutableEventFlow<Unit>()
        val onShowWhatsNew = MutableEventFlow<Unit>()
        val onShowMoonlogWelcome = MutableEventFlow<Unit>()
        val onShowCrashConsent = MutableEventFlow<Unit>()
        val onShowSyncMigrationBanner = MutableEventFlow<Unit>()
        val onShowUpdateBanner = MutableEventFlow<Unit>()

        val isResumeEnabled = readingResumeEnabledUseCase()
                .withErrorHandling()
                .stateIn(
                        scope = viewModelScope + Dispatchers.IO,
                        started = SharingStarted.WhileSubscribed(5000),
                        initialValue = false,
                )

        /** Live recent-history slice used by the Moonlight dashboard. */
        val recentManga = historyRepository.observeAll(8)
                .flowOn(Dispatchers.IO)
                .stateIn(
                        scope = viewModelScope + Dispatchers.IO,
                        started = SharingStarted.WhileSubscribed(5000),
                        initialValue = emptyList(),
                )

        val appUpdate = appUpdateRepository.observeAvailableUpdate()

        val feedCounter = trackingRepository.observeUnreadUpdatesCount()
                .withErrorHandling()
                .stateIn(viewModelScope + Dispatchers.IO, SharingStarted.Lazily, 0)

        val isBottomNavPinned = settings.observeAsFlow(
                AppSettings.KEY_NAV_PINNED,
        ) {
                isNavBarPinned
        }.flowOn(Dispatchers.IO)

        val isIncognitoModeEnabled = settings.observeAsStateFlow(
                scope = viewModelScope + Dispatchers.IO,
                key = AppSettings.KEY_INCOGNITO_MODE,
                valueProducer = { isIncognitoModeEnabled },
        )

        val appMode = settings.observeAsStateFlow(
                scope = viewModelScope + Dispatchers.IO,
                key = AppSettings.KEY_APP_MODE,
                valueProducer = { appMode },
        )

        init {
                launchJob(Dispatchers.IO) {
                        if (!settings.isCrashConsentShown) {
                                onShowCrashConsent.call(Unit)
                        }
                }
                launchJob(Dispatchers.IO) {
                        if (sourcesRepository.isSetupRequired()) {
                                onFirstStart.call(Unit)
                        }
                }
                launchJob(Dispatchers.IO) {
                        if (appUpdateRepository.shouldShowSyncMigrationBanner()) {
                                appUpdateRepository.removeLegacySyncAccount()
                                appUpdateRepository.markSyncMigrationBannerSeen()
                                onShowSyncMigrationBanner.call(Unit)
                        }
                }
                launchJob(Dispatchers.IO) {
                        // Fetch on startup so the in-app indicator reflects the real state.
                        // AppUpdateWorker keeps availableUpdate populated in background every 6h,
                        // but it's an in-memory StateFlow that resets to null on each process start.
                        val update = appUpdateRepository.fetchUpdate()
                        if (update != null) {
                                onShowUpdateBanner.call(Unit)
                        }
                }
        }

        fun checkMoonlogWelcome() {
                launchJob(Dispatchers.IO) {
                        if (database.getMoonlogDao().isMoonlogWelcomePending()) {
                                onShowMoonlogWelcome.call(Unit)
                        } else if (appUpdateRepository.shouldShowWhatsNew()) {
                                onShowWhatsNew.call(Unit)
                        }
                }
        }

        fun markMoonlogWelcomeSeen() {
                launchJob(Dispatchers.IO) {
                        database.getMoonlogDao().markMoonlogWelcomeShown()
                        appUpdateRepository.markWhatsNewSeen()
                }
        }

        fun openLastReader() {
                launchLoadingJob(Dispatchers.IO) {
                        val manga = historyRepository.getLastOrNull() ?: throw EmptyHistoryException()
                        onOpenReader.call(manga)
                }
        }

        fun setIncognitoMode(isEnabled: Boolean) {
                settings.isIncognitoModeEnabled = isEnabled
        }

        fun toggleAppMode() {
                settings.appMode = if (settings.appMode == AppMode.NOVEL) AppMode.MANGA else AppMode.NOVEL
        }
}
