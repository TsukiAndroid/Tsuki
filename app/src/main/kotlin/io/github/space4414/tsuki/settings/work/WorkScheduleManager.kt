package io.github.space4414.tsuki.settings.work

import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import io.github.space4414.tsuki.core.github.AppUpdateWorker
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.util.ext.processLifecycleScope
import io.github.space4414.tsuki.suggestions.ui.SuggestionsWorker
import io.github.space4414.tsuki.sync.work.SyncHealthWorker
import io.github.space4414.tsuki.tracker.work.TrackWorker
import io.github.space4414.tsuki.webviewsource.work.WebViewSourceUpdateWorker
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkScheduleManager @Inject constructor(
        private val settings: AppSettings,
        private val suggestionScheduler: SuggestionsWorker.Scheduler,
        private val trackerScheduler: TrackWorker.Scheduler,
        private val appUpdateScheduler: AppUpdateWorker.Scheduler,
        private val syncHealthScheduler: SyncHealthWorker.Scheduler,
        private val remoteTemplateSyncScheduler: io.github.space4414.tsuki.customsource.work.RemoteTemplateSyncWorker.Scheduler,
        private val webViewUpdateScheduler: WebViewSourceUpdateWorker.Scheduler,
) : SharedPreferences.OnSharedPreferenceChangeListener {

        override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
                when (key) {
                        AppSettings.KEY_TRACKER_ENABLED,
                        AppSettings.KEY_TRACKER_FREQUENCY,
                        AppSettings.KEY_TRACKER_WIFI_ONLY,
                        AppSettings.KEY_TRACKER_CHECK_HOURS -> updateWorker(
                                scheduler = trackerScheduler,
                                isEnabled = settings.isTrackerEnabled,
                                force = key != AppSettings.KEY_TRACKER_ENABLED,
                        )

                        AppSettings.KEY_APP_UPDATE_CHECK_HOURS -> updateWorker(
                                scheduler = appUpdateScheduler,
                                isEnabled = true,
                                force = true,
                        )

                        AppSettings.KEY_SUGGESTIONS,
                        AppSettings.KEY_SUGGESTIONS_WIFI_ONLY -> updateWorker(
                                scheduler = suggestionScheduler,
                                isEnabled = settings.isSuggestionsEnabled,
                                force = key != AppSettings.KEY_SUGGESTIONS,
                        )
                }
        }

        fun init() {
                settings.subscribe(this)
                processLifecycleScope.launch(Dispatchers.IO) {
                        updateWorkerImpl(trackerScheduler, settings.isTrackerEnabled, true) // always force due to adaptive interval
                        updateWorkerImpl(suggestionScheduler, settings.isSuggestionsEnabled, false)
                        updateWorkerImpl(appUpdateScheduler, true, false)
                        updateWorkerImpl(syncHealthScheduler, true, false)
                        updateWorkerImpl(remoteTemplateSyncScheduler, true, false)
                        updateWorkerImpl(webViewUpdateScheduler, true, false)
                }
        }

        private fun updateWorker(scheduler: PeriodicWorkScheduler, isEnabled: Boolean, force: Boolean) {
                processLifecycleScope.launch(Dispatchers.IO) {
                        updateWorkerImpl(scheduler, isEnabled, force)
                }
        }

        private suspend fun updateWorkerImpl(scheduler: PeriodicWorkScheduler, isEnabled: Boolean, force: Boolean) {
                if (force || scheduler.isScheduled() != isEnabled) {
                        if (isEnabled) {
                                scheduler.schedule()
                        } else {
                                scheduler.unschedule()
                        }
                }
        }
}
