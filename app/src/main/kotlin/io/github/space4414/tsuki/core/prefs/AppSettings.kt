package io.github.space4414.tsuki.core.prefs

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.FloatRange
import androidx.appcompat.app.AppCompatDelegate
import androidx.collection.ArraySet
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import androidx.documentfile.provider.DocumentFile
import androidx.preference.PreferenceManager
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.core.model.ZoomMode
import io.github.space4414.tsuki.core.network.DoHProvider
import io.github.space4414.tsuki.core.util.ext.connectivityManager
import io.github.space4414.tsuki.core.util.ext.getEnumValue
import io.github.space4414.tsuki.core.util.ext.observeChanges
import io.github.space4414.tsuki.core.util.ext.putAll
import io.github.space4414.tsuki.core.util.ext.putEnumValue
import io.github.space4414.tsuki.core.util.ext.takeIfReadable
import io.github.space4414.tsuki.core.util.ext.toUriOrNull
import io.github.space4414.tsuki.explore.data.SourcesSortOrder
import io.github.space4414.tsuki.list.domain.ListSortOrder
import io.github.space4414.tsuki.reader.domain.ReaderColorFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import org.koitharu.kotatsu.parsers.model.SortOrder
import org.koitharu.kotatsu.parsers.util.find
import org.koitharu.kotatsu.parsers.util.mapNotNullToSet
import org.koitharu.kotatsu.parsers.util.mapToSet
import org.koitharu.kotatsu.parsers.util.nullIfEmpty
import java.io.File
import java.net.Proxy
import java.util.EnumSet
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSettings internal constructor(
        @ApplicationContext context: Context,
        private val prefs: SharedPreferences,
) {

        @Inject
        constructor(@ApplicationContext context: Context) : this(
                context,
                PreferenceManager.getDefaultSharedPreferences(context),
        )

        private val connectivityManager by lazy { context.connectivityManager }
        var isParsersAutoUpdateEnabled: Boolean
                get() = prefs.getBoolean(KEY_PARSERS_AUTO_UPDATE, true)
                set(value) = prefs.edit { putBoolean(KEY_PARSERS_AUTO_UPDATE, value) }

        private val mangaListBadgesDefault by lazy { ArraySet(context.resources.getStringArray(R.array.values_list_badges)) }

        var appMode: AppMode
                get() = prefs.getEnumValue(KEY_APP_MODE, AppMode.MANGA)
                set(value) = prefs.edit { putEnumValue(KEY_APP_MODE, value) }

        fun observeAppMode(): Flow<AppMode> = observeAsFlow(KEY_APP_MODE) { appMode }

        var listMode: ListMode
                get() = prefs.getEnumValue(KEY_LIST_MODE, ListMode.GRID)
                set(value) = prefs.edit { putEnumValue(KEY_LIST_MODE, value) }

        val theme: Int
                get() = prefs.getString(KEY_THEME, null)?.toIntOrNull()
                        ?: AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

        val colorScheme: ColorScheme
                get() = prefs.getEnumValue(KEY_COLOR_THEME, ColorScheme.default)

        var uiInterface: UiInterface
                get() = prefs.getEnumValue(KEY_UI_INTERFACE, UiInterface.CLASSIC)
                set(value) = prefs.edit { putEnumValue(KEY_UI_INTERFACE, value) }

        var homeDashboardSections: Set<String>
                get() = prefs.getStringSet(KEY_HOME_DASHBOARD_SECTIONS, DEFAULT_HOME_DASHBOARD_SECTIONS)
                        ?.toSet() ?: DEFAULT_HOME_DASHBOARD_SECTIONS
                set(value) = prefs.edit { putStringSet(KEY_HOME_DASHBOARD_SECTIONS, value) }

        var homeDashboardOrder: List<String>
                get() {
                        val saved = prefs.getString(KEY_HOME_DASHBOARD_ORDER, null)
                                ?.split(',')?.filter { it in HOME_DASHBOARD_ORDER_KEYS }.orEmpty()
                        return (saved + DEFAULT_HOME_DASHBOARD_ORDER).distinct()
                }
                set(value) {
                        val normalized = (value.filter { it in HOME_DASHBOARD_ORDER_KEYS } + DEFAULT_HOME_DASHBOARD_ORDER).distinct()
                        prefs.edit { putString(KEY_HOME_DASHBOARD_ORDER, normalized.joinToString(",")) }
                }

                var homeQuickAccessOrder: List<String>
                get() {
                        val saved = prefs.getString(KEY_HOME_QUICK_ACCESS_ORDER, null)
                                ?.split(',')?.filter { it in HOME_QUICK_ACCESS_KEYS }.orEmpty()
                        return (saved + DEFAULT_HOME_QUICK_ACCESS_ORDER).distinct()
                }
                set(value) {
                        val normalized = (value.filter { it in HOME_QUICK_ACCESS_KEYS } + DEFAULT_HOME_QUICK_ACCESS_ORDER).distinct()
                        prefs.edit { putString(KEY_HOME_QUICK_ACCESS_ORDER, normalized.joinToString(",")) }
                }

        var homeWelcomeHeaderVisible: Boolean
                get() = prefs.getBoolean(KEY_HOME_WELCOME_HEADER_VISIBLE, true)
                set(value) = prefs.edit { putBoolean(KEY_HOME_WELCOME_HEADER_VISIBLE, value) }

        var homeQuickAccessCompact: Boolean
                get() = prefs.getBoolean(KEY_HOME_QUICK_ACCESS_COMPACT, false)
                set(value) = prefs.edit { putBoolean(KEY_HOME_QUICK_ACCESS_COMPACT, value) }

        var homeRecentMangaCompact: Boolean
                get() = prefs.getBoolean(KEY_HOME_RECENT_MANGA_COMPACT, false)
                set(value) = prefs.edit { putBoolean(KEY_HOME_RECENT_MANGA_COMPACT, value) }

        var homeBannerAnimations: Boolean
                get() = prefs.getBoolean(KEY_HOME_BANNER_ANIMATIONS, true)
                set(value) = prefs.edit { putBoolean(KEY_HOME_BANNER_ANIMATIONS, value) }

        var homeBannerBlurIntensity: Int
                get() = prefs.getInt(KEY_HOME_BANNER_BLUR_INTENSITY, 2).coerceIn(0, 10)
                set(value) = prefs.edit { putInt(KEY_HOME_BANNER_BLUR_INTENSITY, value.coerceIn(0, 10)) }

        var homeBannerAnimationSpeedSeconds: Int
                get() = prefs.getInt(KEY_HOME_BANNER_ANIMATION_SPEED, 16).coerceIn(4, 30)
                set(value) = prefs.edit { putInt(KEY_HOME_BANNER_ANIMATION_SPEED, value.coerceIn(4, 30)) }

        var detailsBackgroundBrightness: Int
                get() = prefs.getInt(KEY_DETAILS_BACKGROUND_BRIGHTNESS, 125).coerceIn(50, 200)
                set(value) = prefs.edit { putInt(KEY_DETAILS_BACKGROUND_BRIGHTNESS, value.coerceIn(50, 200)) }

        var detailsBackgroundBlurIntensity: Int
                get() = prefs.getInt(KEY_DETAILS_BACKGROUND_BLUR_INTENSITY, 2).coerceIn(0, 10)
                set(value) = prefs.edit { putInt(KEY_DETAILS_BACKGROUND_BLUR_INTENSITY, value.coerceIn(0, 10)) }

        var detailsBackgroundAnimationSpeedSeconds: Int
                get() = prefs.getInt(KEY_DETAILS_BACKGROUND_ANIMATION_SPEED, 16).coerceIn(4, 30)
                set(value) = prefs.edit { putInt(KEY_DETAILS_BACKGROUND_ANIMATION_SPEED, value.coerceIn(4, 30)) }

        var homeBannerRotationIntervalSeconds: Int
                get() = prefs.getInt(KEY_HOME_BANNER_ROTATION_INTERVAL, 4).coerceIn(1, 10)
                set(value) = prefs.edit { putInt(KEY_HOME_BANNER_ROTATION_INTERVAL, value.coerceIn(1, 10)) }

        var homeMoonCompanionEnabled: Boolean
                get() = prefs.getBoolean(KEY_HOME_MOON_COMPANION_ENABLED, true)
                set(value) = prefs.edit { putBoolean(KEY_HOME_MOON_COMPANION_ENABLED, value) }

        /**
         * Whether the user has explicitly selected a color scheme. Moonlight uses its
         * own palette by default only when no existing theme choice needs preserving.
         */
        val hasExplicitColorScheme: Boolean
                get() = prefs.contains(KEY_COLOR_THEME)

        val isAmoledTheme: Boolean
                get() = prefs.getBoolean(KEY_THEME_AMOLED, false)

        var mainNavItems: List<NavItem>
                get() {
                        val raw = prefs.getString(KEY_NAV_MAIN, null)?.split(',')
                        return if (raw.isNullOrEmpty()) {
                                listOf(NavItem.HISTORY, NavItem.FAVORITES, NavItem.EXPLORE, NavItem.FEED)
                        } else {
                                raw.mapNotNull { x -> NavItem.entries.find(x) }.ifEmpty { listOf(NavItem.EXPLORE) }
                        }
                }
                set(value) {
                        prefs.edit {
                                putString(KEY_NAV_MAIN, value.joinToString(",") { it.name })
                        }
                }

        val isNavLabelsVisible: Boolean
                get() = prefs.getBoolean(KEY_NAV_LABELS, false)

        val isNavBarPinned: Boolean
                get() = prefs.getBoolean(KEY_NAV_PINNED, false)

        /**
         * Hide the status bar and navigation bar app-wide using sticky-immersive mode.
         * Available on all API 23+ devices (the app's entire supported range).
         * The reader overrides this with its own fullscreen toggle.
         */
        val isAppImmersiveModeEnabled: Boolean
                get() = prefs.getBoolean(KEY_APP_FULLSCREEN, false)

        val isMainFabEnabled: Boolean
                get() = prefs.getBoolean(KEY_MAIN_FAB, true)

        var gridSize: Int
                get() = prefs.getInt(KEY_GRID_SIZE, 100)
                set(value) = prefs.edit { putInt(KEY_GRID_SIZE, value) }

        var gridSizePages: Int
                get() = prefs.getInt(KEY_GRID_SIZE_PAGES, 100)
                set(value) = prefs.edit { putInt(KEY_GRID_SIZE_PAGES, value) }

        val coverAlpha: Float
                get() = prefs.getInt(KEY_COVER_ALPHA, 100) / 100.0f

        var coverBackgroundAlpha: Int
                get() = prefs.getInt(KEY_COVER_BACKGROUND_ALPHA, 40)
                set(value) = prefs.edit { putInt(KEY_COVER_BACKGROUND_ALPHA, value) }

        var continueButtonAlpha: Int
                get() = prefs.getInt(KEY_CONTINUE_BUTTON_ALPHA, 100)
                set(value) = prefs.edit { putInt(KEY_CONTINUE_BUTTON_ALPHA, value) }

        var isTransparentContinueButton: Boolean
                get() = prefs.getBoolean(KEY_TRANSPARENT_CONTINUE_BUTTON, false)
                set(value) = prefs.edit { putBoolean(KEY_TRANSPARENT_CONTINUE_BUTTON, value) }

        var navBarAlpha: Int
                get() = prefs.getInt(KEY_NAV_BAR_ALPHA, 100)
                set(value) = prefs.edit { putInt(KEY_NAV_BAR_ALPHA, value) }

        var searchBarAlpha: Int
                get() = prefs.getInt(KEY_SEARCH_BAR_ALPHA, 100)
                set(value) = prefs.edit { putInt(KEY_SEARCH_BAR_ALPHA, value) }

        var isTransparentNavBar: Boolean
                get() = prefs.getBoolean(KEY_TRANSPARENT_NAV_BAR, false)
                set(value) = prefs.edit { putBoolean(KEY_TRANSPARENT_NAV_BAR, value) }

        var isTransparentSearchBar: Boolean
                get() = prefs.getBoolean(KEY_TRANSPARENT_SEARCH_BAR, false)
                set(value) = prefs.edit { putBoolean(KEY_TRANSPARENT_SEARCH_BAR, value) }

        var isThemeAdaptiveGlassBars: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_GLASS_BARS, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_GLASS_BARS, value) }

        var adaptiveNavBarFillOpacity: Int
                get() = prefs.getInt(KEY_ADAPTIVE_NAV_BAR_FILL_OPACITY, 14)
                set(value) = prefs.edit { putInt(KEY_ADAPTIVE_NAV_BAR_FILL_OPACITY, value.coerceIn(0, 100)) }

        var isGlassyExploreButtons: Boolean
                get() = prefs.getBoolean(KEY_GLASSY_EXPLORE_BUTTONS, true)
                set(value) = prefs.edit { putBoolean(KEY_GLASSY_EXPLORE_BUTTONS, value) }

        var isThemeAdaptiveExploreButtons: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_EXPLORE_BUTTONS, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_EXPLORE_BUTTONS, value) }
        var isThemeAdaptiveExploreButtonContent: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_EXPLORE_BUTTON_CONTENT, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_EXPLORE_BUTTON_CONTENT, value) }
        var isTransparentExploreButtons: Boolean
                get() = prefs.getBoolean(KEY_TRANSPARENT_EXPLORE_BUTTONS, false)
                set(value) = prefs.edit { putBoolean(KEY_TRANSPARENT_EXPLORE_BUTTONS, value) }

        var isThemeAdaptiveTopDownloads: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_TOP_DOWNLOADS, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_TOP_DOWNLOADS, value) }
        var isThemeAdaptiveTopIncognito: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_TOP_INCOGNITO, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_TOP_INCOGNITO, value) }
        var isThemeAdaptiveTopSettings: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_TOP_SETTINGS, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_TOP_SETTINGS, value) }
        var isThemeAdaptiveTopDownloadsContent: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_TOP_DOWNLOADS_CONTENT, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_TOP_DOWNLOADS_CONTENT, value) }
        var isThemeAdaptiveTopIncognitoContent: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_TOP_INCOGNITO_CONTENT, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_TOP_INCOGNITO_CONTENT, value) }
        var isThemeAdaptiveTopSettingsContent: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_TOP_SETTINGS_CONTENT, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_TOP_SETTINGS_CONTENT, value) }
        var isThemeAdaptiveQuickFilters: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_QUICK_FILTERS, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_QUICK_FILTERS, value) }
        var isThemeAdaptiveQuickFilterContent: Boolean
                get() = prefs.getBoolean(KEY_THEME_ADAPTIVE_QUICK_FILTER_CONTENT, false)
                set(value) = prefs.edit { putBoolean(KEY_THEME_ADAPTIVE_QUICK_FILTER_CONTENT, value) }
        var isTransparentQuickFilters: Boolean
                get() = prefs.getBoolean(KEY_TRANSPARENT_QUICK_FILTERS, false)
                set(value) = prefs.edit { putBoolean(KEY_TRANSPARENT_QUICK_FILTERS, value) }
        var isGlassyQuickFilters: Boolean
                get() = prefs.getBoolean(KEY_GLASSY_QUICK_FILTERS, false)
                set(value) = prefs.edit { putBoolean(KEY_GLASSY_QUICK_FILTERS, value) }

      var navBarBlurIntensity: Int
                get() = prefs.getInt(KEY_NAV_BAR_BLUR, 0)
                set(value) = prefs.edit { putInt(KEY_NAV_BAR_BLUR, value) }


        var isNavBarBlurEnabled: Boolean
                get() = prefs.getBoolean(KEY_NAV_BAR_BLUR_ENABLED, false)
                set(value) = prefs.edit { putBoolean(KEY_NAV_BAR_BLUR_ENABLED, value) }


        var navBarBlurTintAlpha: Int
                get() = prefs.getInt(KEY_NAV_BAR_BLUR_TINT, 30)
                set(value) = prefs.edit { putInt(KEY_NAV_BAR_BLUR_TINT, value) }


        // ── Performance prefs ──────────────────────────────────────────────────
        var blurFps: Int
                get() = prefs.getInt(KEY_BLUR_FPS, 30)
                set(value) = prefs.edit { putInt(KEY_BLUR_FPS, value) }

        var blurCaptureQuality: Int
                get() = prefs.getInt(KEY_BLUR_CAPTURE_QUALITY, 25)
                set(value) = prefs.edit { putInt(KEY_BLUR_CAPTURE_QUALITY, value) }

        var isBlurIdleSkipEnabled: Boolean
                get() = prefs.getBoolean(KEY_BLUR_SKIP_IDLE, false)
                set(value) = prefs.edit { putBoolean(KEY_BLUR_SKIP_IDLE, value) }

        var isPerformanceModeEnabled: Boolean
                get() = prefs.getBoolean(KEY_PERFORMANCE_MODE, false)
                set(value) = prefs.edit { putBoolean(KEY_PERFORMANCE_MODE, value) }

        var backgroundBlurIntensity: Int
                get() = prefs.getInt(KEY_BG_BLUR_INTENSITY, 75)
                set(value) = prefs.edit { putInt(KEY_BG_BLUR_INTENSITY, value) }

        var historyBackgroundSource: String
                get() = prefs.getString(KEY_HISTORY_BG_SOURCE, HISTORY_BG_MANGA_COVER) ?: HISTORY_BG_MANGA_COVER
                set(value) = prefs.edit { putString(KEY_HISTORY_BG_SOURCE, value) }

        var isHistoryBackgroundEnabled: Boolean
                get() = prefs.getBoolean(KEY_HISTORY_BG_ENABLED, true)
                set(value) = prefs.edit { putBoolean(KEY_HISTORY_BG_ENABLED, value) }

        var isFavouritesBackgroundEnabled: Boolean
                get() = prefs.getBoolean(KEY_FAVOURITES_BG_ENABLED, false)
                set(value) = prefs.edit { putBoolean(KEY_FAVOURITES_BG_ENABLED, value) }

        var isFeedBackgroundEnabled: Boolean
                get() = prefs.getBoolean(KEY_FEED_BG_ENABLED, false)
                set(value) = prefs.edit { putBoolean(KEY_FEED_BG_ENABLED, value) }

        var isExploreBackgroundEnabled: Boolean
                get() = prefs.getBoolean(KEY_EXPLORE_BG_ENABLED, true)
                set(value) = prefs.edit { putBoolean(KEY_EXPLORE_BG_ENABLED, value) }

        val isQuickFilterEnabled: Boolean
                get() = prefs.getBoolean(KEY_QUICK_FILTER, true)

        val isDescriptionExpanded: Boolean
                get() = !prefs.getBoolean(KEY_COLLAPSE_DESCRIPTION, true)

        var historyListMode: ListMode
                get() = prefs.getEnumValue(KEY_LIST_MODE_HISTORY, listMode)
                set(value) = prefs.edit { putEnumValue(KEY_LIST_MODE_HISTORY, value) }

        var suggestionsListMode: ListMode
                get() = prefs.getEnumValue(KEY_LIST_MODE_SUGGESTIONS, listMode)
                set(value) = prefs.edit { putEnumValue(KEY_LIST_MODE_SUGGESTIONS, value) }

        var favoritesListMode: ListMode
                get() = prefs.getEnumValue(KEY_LIST_MODE_FAVORITES, listMode)
                set(value) = prefs.edit { putEnumValue(KEY_LIST_MODE_FAVORITES, value) }

        var isNsfwContentDisabled: Boolean
                get() = prefs.getBoolean(KEY_DISABLE_NSFW, true)
                
                set(value) = prefs.edit { putBoolean(KEY_DISABLE_NSFW, value) }

        var sourcesLanguageFilter: Set<String>
                get() = prefs.getStringSet(KEY_SOURCES_LANGUAGE_FILTER, emptySet()) ?: emptySet()
                set(value) = prefs.edit { putStringSet(KEY_SOURCES_LANGUAGE_FILTER, value) }

        var appLocales: LocaleListCompat
                get() {
                        val raw = prefs.getString(KEY_APP_LOCALE, null)
                        return LocaleListCompat.forLanguageTags(raw)
                }
                set(value) {
                        prefs.edit {
                                putString(KEY_APP_LOCALE, value.toLanguageTags())
                        }
                }

        var isReaderDoubleOnLandscape: Boolean
                get() = prefs.getBoolean(KEY_READER_DOUBLE_PAGES, false)
                set(value) = prefs.edit { putBoolean(KEY_READER_DOUBLE_PAGES, value) }

        var isReaderDoubleOnFoldable: Boolean
                get() = prefs.getBoolean(KEY_READER_DOUBLE_FOLDABLE, false)
                set(value) = prefs.edit { putBoolean(KEY_READER_DOUBLE_FOLDABLE, value) }

        @get:FloatRange(0.0, 1.0)
        var readerDoublePagesSensitivity: Float
                get() = prefs.getFloat(KEY_READER_DOUBLE_PAGES_SENSITIVITY, 0.5f)
                set(@FloatRange(0.0, 1.0) value) = prefs.edit { putFloat(KEY_READER_DOUBLE_PAGES_SENSITIVITY, value) }

        val readerScreenOrientation: Int
                get() = prefs.getString(KEY_READER_ORIENTATION, null)?.toIntOrNull()
                        ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        val isReaderVolumeButtonsEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_VOLUME_BUTTONS, false)

        val isReaderZoomButtonsEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_ZOOM_BUTTONS, false)

        val isReaderControlAlwaysLTR: Boolean
                get() = prefs.getBoolean(KEY_READER_CONTROL_LTR, false)

        val isReaderNavigationInverted: Boolean
                get() = prefs.getBoolean(KEY_READER_NAVIGATION_INVERTED, false)

        var readerControlsOpacity: Int
            get() = prefs.getInt(KEY_READER_CONTROLS_OPACITY, 50)
            set(value) = prefs.edit { putInt(KEY_READER_CONTROLS_OPACITY, value) }

        var isReaderTransparentControls: Boolean
                get() = prefs.getBoolean(KEY_READER_TRANSPARENT, false)
                set(value) = prefs.edit { putBoolean(KEY_READER_TRANSPARENT, value) }

        var moonlightReaderControlsLayout: MoonlightReaderControlsLayout
                get() = prefs.getEnumValue(KEY_MOONLIGHT_READER_LAYOUT, MoonlightReaderControlsLayout.FLOATING)
                set(value) = prefs.edit { putEnumValue(KEY_MOONLIGHT_READER_LAYOUT, value) }

        val isReaderFullscreenEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_FULLSCREEN, true)

        /** Keep Android status/navigation bars hidden while reader controls are visible. */
        val isReaderSystemBarsHiddenWithControls: Boolean
                get() = prefs.getBoolean(KEY_READER_KEEP_SYSTEM_BARS_HIDDEN, false)

        val isReaderOptimizationEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_OPTIMIZE, false)

        val readerControls: Set<ReaderControl>
                get() = prefs.getStringSet(KEY_READER_CONTROLS, null)?.mapNotNullTo(EnumSet.noneOf(ReaderControl::class.java)) {
                        ReaderControl.entries.find(it)
                } ?: ReaderControl.DEFAULT

        val isOfflineCheckDisabled: Boolean
                get() = prefs.getBoolean(KEY_OFFLINE_DISABLED, false)

        var isAllFavouritesVisible: Boolean
                get() = prefs.getBoolean(KEY_ALL_FAVOURITES_VISIBLE, true)
                set(value) = prefs.edit { putBoolean(KEY_ALL_FAVOURITES_VISIBLE, value) }

        val isTrackerEnabled: Boolean
                get() = prefs.getBoolean(KEY_TRACKER_ENABLED, true)

        val isTrackerWifiOnly: Boolean
                get() = prefs.getBoolean(KEY_TRACKER_WIFI_ONLY, false)

        val trackerFrequencyFactor: Float
                get() = prefs.getString(KEY_TRACKER_FREQUENCY, null)?.toFloatOrNull() ?: 1f

        val trackerCheckIntervalHours: Int
                get() = prefs.getString(KEY_TRACKER_CHECK_HOURS, null)?.toIntOrNull() ?: 6

        val appUpdateCheckIntervalHours: Int
                get() = prefs.getString(KEY_APP_UPDATE_CHECK_HOURS, null)?.toIntOrNull() ?: 6

        val isTrackerNotificationsEnabled: Boolean
                get() = prefs.getBoolean(KEY_TRACKER_NOTIFICATIONS, true)

        val isTrackerNsfwDisabled: Boolean
                get() = prefs.getBoolean(KEY_TRACKER_NO_NSFW, false)

        val trackerDownloadStrategy: TrackerDownloadStrategy
                get() = prefs.getEnumValue(KEY_TRACKER_DOWNLOAD, TrackerDownloadStrategy.DISABLED)

        var notificationSound: Uri
                get() = prefs.getString(KEY_NOTIFICATIONS_SOUND, null)?.toUriOrNull()
                        ?: Settings.System.DEFAULT_NOTIFICATION_URI
                set(value) = prefs.edit { putString(KEY_NOTIFICATIONS_SOUND, value.toString()) }

        val notificationVibrate: Boolean
                get() = prefs.getBoolean(KEY_NOTIFICATIONS_VIBRATE, false)

        val notificationLight: Boolean
                get() = prefs.getBoolean(KEY_NOTIFICATIONS_LIGHT, true)

        val readerAnimation: ReaderAnimation
                get() = prefs.getEnumValue(KEY_READER_ANIMATION, ReaderAnimation.DEFAULT)

        val readerBackground: ReaderBackground
                get() = prefs.getEnumValue(KEY_READER_BACKGROUND, ReaderBackground.DEFAULT)

        val defaultReaderMode: ReaderMode
                get() = prefs.getEnumValue(KEY_READER_MODE, ReaderMode.STANDARD)

        val isReaderModeDetectionEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_MODE_DETECT, true)

        var isHistoryGroupingEnabled: Boolean
                get() = prefs.getBoolean(KEY_HISTORY_GROUPING, true)
                set(value) = prefs.edit { putBoolean(KEY_HISTORY_GROUPING, value) }

        var isUpdatedGroupingEnabled: Boolean
                get() = prefs.getBoolean(KEY_UPDATED_GROUPING, true)
                set(value) = prefs.edit { putBoolean(KEY_UPDATED_GROUPING, value) }

        var isFeedHeaderVisible: Boolean
                get() = prefs.getBoolean(KEY_FEED_HEADER, true)
                set(value) = prefs.edit { putBoolean(KEY_FEED_HEADER, value) }

        val progressIndicatorMode: ProgressIndicatorMode
                get() = prefs.getEnumValue(KEY_PROGRESS_INDICATORS, ProgressIndicatorMode.PERCENT_READ)

        var incognitoModeForNsfw: TriStateOption
                get() = prefs.getEnumValue(KEY_INCOGNITO_NSFW, TriStateOption.ASK)
                set(value) = prefs.edit { putEnumValue(KEY_INCOGNITO_NSFW, value) }

        fun getIncognitoModeForManga(mangaId: Long): TriStateOption? {
                val value = prefs.getString(mangaIncognitoKey(mangaId), null) ?: return null
                return runCatching { TriStateOption.valueOf(value) }.getOrNull()
        }

        fun setIncognitoModeForManga(mangaId: Long, value: Boolean) {
                prefs.edit {
                        putString(mangaIncognitoKey(mangaId), if (value) TriStateOption.ENABLED.name else TriStateOption.DISABLED.name)
                }
        }

        fun hasIncognitoModeForManga(mangaId: Long): Boolean = prefs.contains(mangaIncognitoKey(mangaId))

        fun clearIncognitoModeForManga(mangaId: Long) {
                prefs.edit { remove(mangaIncognitoKey(mangaId)) }
        }

        var isIncognitoModeEnabled: Boolean
                get() = prefs.getBoolean(KEY_INCOGNITO_MODE, false)
                set(value) = prefs.edit { putBoolean(KEY_INCOGNITO_MODE, value) }

        var isDeveloperModeEnabled: Boolean
                get() = prefs.getBoolean(KEY_DEVELOPER_MODE, false)
                set(value) = prefs.edit { putBoolean(KEY_DEVELOPER_MODE, value) }

        val isReaderMultiTaskEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_MULTITASK, false)

        var isChaptersReverse: Boolean
                get() = prefs.getBoolean(KEY_REVERSE_CHAPTERS, false)
                set(value) = prefs.edit { putBoolean(KEY_REVERSE_CHAPTERS, value) }

        var isChaptersGridView: Boolean
                get() = prefs.getBoolean(KEY_GRID_VIEW_CHAPTERS, false)
                set(value) = prefs.edit { putBoolean(KEY_GRID_VIEW_CHAPTERS, value) }

        val zoomMode: ZoomMode
                get() = prefs.getEnumValue(KEY_ZOOM_MODE, ZoomMode.FIT_CENTER)

        val trackSources: Set<String>
                get() = prefs.getStringSet(KEY_TRACK_SOURCES, null) ?: setOf(TRACK_FAVOURITES)

        var appPassword: String?
                get() = prefs.getString(KEY_APP_PASSWORD, null)
                set(value) = prefs.edit {
                        if (value != null) putString(KEY_APP_PASSWORD, value) else remove(KEY_APP_PASSWORD)
                }

        var isAppPasswordNumeric: Boolean
                get() = prefs.getBoolean(KEY_APP_PASSWORD_NUMERIC, false)
                set(value) = prefs.edit { putBoolean(KEY_APP_PASSWORD_NUMERIC, value) }

        val searchSuggestionTypes: Set<SearchSuggestionType>
                get() = prefs.getStringSet(KEY_SEARCH_SUGGESTION_TYPES, null)?.let { stringSet ->
                        stringSet.mapNotNullTo(EnumSet.noneOf(SearchSuggestionType::class.java)) { x ->
                                enumValueOf<SearchSuggestionType>(x)
                        }
                } ?: EnumSet.allOf(SearchSuggestionType::class.java)

        var isBiometricProtectionEnabled: Boolean
                get() = prefs.getBoolean(KEY_PROTECT_APP_BIOMETRIC, true)
                set(value) = prefs.edit { putBoolean(KEY_PROTECT_APP_BIOMETRIC, value) }

        val isMirrorSwitchingEnabled: Boolean
                get() = prefs.getBoolean(KEY_MIRROR_SWITCHING, false)

        val isExitConfirmationEnabled: Boolean
                get() = prefs.getBoolean(KEY_EXIT_CONFIRM, false)

        val isDynamicShortcutsEnabled: Boolean
                get() = prefs.getBoolean(KEY_SHORTCUTS, true)

        val isUnstableUpdatesAllowed: Boolean
                get() = prefs.getBoolean(KEY_UPDATES_UNSTABLE, false)

        val isPagesTabEnabled: Boolean
                get() = prefs.getBoolean(KEY_PAGES_TAB, true)

        val defaultDetailsTab: Int
                get() = if (isPagesTabEnabled) {
                        val raw = prefs.getString(KEY_DETAILS_TAB, null)?.toIntOrNull() ?: -1
                        if (raw == -1) {
                                lastDetailsTab
                        } else {
                                raw
                        }.coerceIn(0, 2)
                } else {
                        0
                }

        var lastDetailsTab: Int
                get() = prefs.getInt(KEY_DETAILS_LAST_TAB, 0)
                set(value) = prefs.edit { putInt(KEY_DETAILS_LAST_TAB, value) }

        val isContentPrefetchEnabled: Boolean
                get() {
                        if (isBackgroundNetworkRestricted()) {
                                return false
                        }
                        val policy =
                                NetworkPolicy.from(prefs.getString(KEY_PREFETCH_CONTENT, null), NetworkPolicy.NEVER)
                        return policy.isNetworkAllowed(connectivityManager)
                }

        var sourcesSortOrder: SourcesSortOrder
                get() = prefs.getEnumValue(KEY_SOURCES_ORDER, SourcesSortOrder.MANUAL)
                set(value) = prefs.edit { putEnumValue(KEY_SOURCES_ORDER, value) }

        var isSourcesGridMode: Boolean
                get() = prefs.getBoolean(KEY_SOURCES_GRID, true)
                set(value) = prefs.edit { putBoolean(KEY_SOURCES_GRID, value) }

        var sourcesVersion: Int
                get() = prefs.getInt(KEY_SOURCES_VERSION, 0)
                set(value) = prefs.edit { putInt(KEY_SOURCES_VERSION, value) }

        var isAllSourcesEnabled: Boolean
                get() = prefs.getBoolean(KEY_SOURCES_ENABLED_ALL, false)
                set(value) = prefs.edit { putBoolean(KEY_SOURCES_ENABLED_ALL, value) }

        val isPagesNumbersEnabled: Boolean
                get() = prefs.getBoolean(KEY_PAGES_NUMBERS, false)

        val screenshotsPolicy: ScreenshotsPolicy
                get() = prefs.getEnumValue(KEY_SCREENSHOTS_POLICY, ScreenshotsPolicy.ALLOW)

        val isAdBlockEnabled: Boolean
                get() = prefs.getBoolean(KEY_ADBLOCK, false)

        var userSpecifiedMangaDirectories: Set<File>
                get() {
                        val set = prefs.getStringSet(KEY_LOCAL_MANGA_DIRS, emptySet()).orEmpty()
                        return set.mapNotNullToSet { File(it).takeIfReadable() }
                }
                set(value) {
                        val set = value.mapToSet { it.absolutePath }
                        prefs.edit { putStringSet(KEY_LOCAL_MANGA_DIRS, set) }
                }

        var userSpecifiedNovelDirectories: Set<File>
                get() {
                        val set = prefs.getStringSet(KEY_LOCAL_NOVEL_DIRS, emptySet()).orEmpty()
                        return set.mapNotNullToSet { File(it).takeIfReadable() }
                }
                set(value) {
                        val set = value.mapToSet { it.absolutePath }
                        prefs.edit { putStringSet(KEY_LOCAL_NOVEL_DIRS, set) }
                }

        var mangaStorageDir: File?
                get() = prefs.getString(KEY_LOCAL_STORAGE, null)?.let {
                        File(it)
                }?.takeIf { it.exists() && it in userSpecifiedMangaDirectories }
                set(value) = prefs.edit {
                        if (value == null) {
                                remove(KEY_LOCAL_STORAGE)
                        } else {
                                val userDirs = userSpecifiedMangaDirectories
                                if (value !in userDirs) {
                                        userSpecifiedMangaDirectories = userDirs + value
                                }
                                putString(KEY_LOCAL_STORAGE, value.path)
                        }
                }

        var allowDownloadOnMeteredNetwork: TriStateOption
                get() = prefs.getEnumValue(KEY_DOWNLOADS_METERED_NETWORK, TriStateOption.ASK)
                set(value) = prefs.edit { putEnumValue(KEY_DOWNLOADS_METERED_NETWORK, value) }

        val preferredDownloadFormat: DownloadFormat
                get() = prefs.getEnumValue(KEY_DOWNLOADS_FORMAT, DownloadFormat.AUTOMATIC)

        var isSuggestionsEnabled: Boolean
                get() = prefs.getBoolean(KEY_SUGGESTIONS, false)
                set(value) = prefs.edit { putBoolean(KEY_SUGGESTIONS, value) }

        val isSuggestionsWiFiOnly: Boolean
                get() = prefs.getBoolean(KEY_SUGGESTIONS_WIFI_ONLY, false)

        val isSuggestionsExcludeNsfw: Boolean
                get() = prefs.getBoolean(KEY_SUGGESTIONS_EXCLUDE_NSFW, false)

        val isSuggestionsIncludeDisabledSources: Boolean
                get() = prefs.getBoolean(KEY_SUGGESTIONS_DISABLED_SOURCES, false)

        val isSuggestionsNotificationAvailable: Boolean
                get() = prefs.getBoolean(KEY_SUGGESTIONS_NOTIFICATIONS, false)

        val suggestionsTagsBlacklist: Set<String>
                get() {
                        val string = prefs.getString(KEY_SUGGESTIONS_EXCLUDE_TAGS, null)?.trimEnd(' ', ',')
                        if (string.isNullOrEmpty()) {
                                return emptySet()
                        }
                        return string.split(',').mapToSet { it.trim() }
                }

        val isReaderBarEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_BAR, true)

        val isReaderBarTransparent: Boolean
                get() = prefs.getBoolean(KEY_READER_BAR_TRANSPARENT, true)

        val isReaderChapterToastEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_CHAPTER_TOAST, true)

        val isReaderKeepScreenOn: Boolean
                get() = prefs.getBoolean(KEY_READER_SCREEN_ON, true)

        /** Haptic feedback on page and chapter turns. Available on all API 23+ devices. */
        val isReaderHapticEnabled: Boolean
                get() = prefs.getBoolean(KEY_READER_HAPTIC, false)

        var readerColorFilter: ReaderColorFilter?
                get() = runCatching {
                        ReaderColorFilter(
                                brightness = prefs.getFloat(KEY_CF_BRIGHTNESS, ReaderColorFilter.EMPTY.brightness),
                                contrast = prefs.getFloat(KEY_CF_CONTRAST, ReaderColorFilter.EMPTY.contrast),
                                isInverted = prefs.getBoolean(KEY_CF_INVERTED, ReaderColorFilter.EMPTY.isInverted),
                                isGrayscale = prefs.getBoolean(KEY_CF_GRAYSCALE, ReaderColorFilter.EMPTY.isGrayscale),
                                isBookBackground = prefs.getBoolean(KEY_CF_BOOK, ReaderColorFilter.EMPTY.isBookBackground),
                        ).takeUnless { it.isEmpty }
                }.getOrNull()
                set(value) {
                        prefs.edit {
                                if (value != null) {
                                        putFloat(KEY_CF_BRIGHTNESS, value.brightness)
                                        putFloat(KEY_CF_CONTRAST, value.contrast)
                                        putBoolean(KEY_CF_INVERTED, value.isInverted)
                                        putBoolean(KEY_CF_GRAYSCALE, value.isGrayscale)
                                        putBoolean(KEY_CF_BOOK, value.isBookBackground)
                                } else {
                                        remove(KEY_CF_BRIGHTNESS)
                                        remove(KEY_CF_CONTRAST)
                                        remove(KEY_CF_INVERTED)
                                        remove(KEY_CF_GRAYSCALE)
                                        remove(KEY_CF_BOOK)
                                }
                        }
                }

        val imagesProxy: Int
                get() {
                        val raw = prefs.getString(KEY_IMAGES_PROXY, null)?.toIntOrNull()
                        return raw ?: if (prefs.getBoolean(KEY_IMAGES_PROXY_OLD, false)) 0 else -1
                }

        val dnsOverHttps: DoHProvider
                get() = prefs.getEnumValue(KEY_DOH, DoHProvider.NONE)

        var isSSLBypassEnabled: Boolean
                get() = prefs.getBoolean(KEY_SSL_BYPASS, false)
                set(value) = prefs.edit { putBoolean(KEY_SSL_BYPASS, value) }

        val proxyType: Proxy.Type
                get() {
                        val raw = prefs.getString(KEY_PROXY_TYPE, null) ?: return Proxy.Type.DIRECT
                        return enumValues<Proxy.Type>().find { it.name == raw } ?: Proxy.Type.DIRECT
                }

        val proxyAddress: String?
                get() = prefs.getString(KEY_PROXY_ADDRESS, null)

        val proxyPort: Int
                get() = prefs.getString(KEY_PROXY_PORT, null)?.toIntOrNull() ?: 0

        val proxyLogin: String?
                get() = prefs.getString(KEY_PROXY_LOGIN, null)?.nullIfEmpty()

        val proxyPassword: String?
                get() = prefs.getString(KEY_PROXY_PASSWORD, null)?.nullIfEmpty()

        var localListOrder: SortOrder
                get() = prefs.getEnumValue(KEY_LOCAL_LIST_ORDER, SortOrder.NEWEST)
                set(value) = prefs.edit { putEnumValue(KEY_LOCAL_LIST_ORDER, value) }

        var historySortOrder: ListSortOrder
                get() = prefs.getEnumValue(KEY_HISTORY_ORDER, ListSortOrder.LAST_READ)
                set(value) = prefs.edit { putEnumValue(KEY_HISTORY_ORDER, value) }

        var allFavoritesSortOrder: ListSortOrder
                get() = prefs.getEnumValue(KEY_FAVORITES_ORDER, ListSortOrder.NEWEST)
                set(value) = prefs.edit { putEnumValue(KEY_FAVORITES_ORDER, value) }

        val isRelatedMangaEnabled: Boolean
                get() = prefs.getBoolean(KEY_RELATED_MANGA, true)

        val isWebtoonZoomEnabled: Boolean
                get() = prefs.getBoolean(KEY_WEBTOON_ZOOM, true)

        var isWebtoonGapsEnabled: Boolean
                get() = prefs.getBoolean(KEY_WEBTOON_GAPS, false)
                set(value) = prefs.edit { putBoolean(KEY_WEBTOON_GAPS, value) }

        var isWebtoonPullGestureEnabled: Boolean
                get() = prefs.getBoolean(KEY_WEBTOON_PULL_GESTURE, false)
                set(value) = prefs.edit { putBoolean(KEY_WEBTOON_PULL_GESTURE, value) }

        @get:FloatRange(from = 0.0, to = 0.5)
        val defaultWebtoonZoomOut: Float
                get() = prefs.getInt(KEY_WEBTOON_ZOOM_OUT, 0).coerceIn(0, 50) / 100f

        @get:FloatRange(from = 0.0, to = 1.0)
        var readerAutoscrollSpeed: Float
                get() = prefs.getFloat(KEY_READER_AUTOSCROLL_SPEED, 0f)
                set(@FloatRange(from = 0.0, to = 1.0) value) = prefs.edit {
                        putFloat(
                                KEY_READER_AUTOSCROLL_SPEED,
                                value,
                        )
                }

        var isReaderAutoscrollFabVisible: Boolean
                get() = prefs.getBoolean(KEY_READER_AUTOSCROLL_FAB, true)
                set(value) = prefs.edit { putBoolean(KEY_READER_AUTOSCROLL_FAB, value) }

        val isPagesPreloadEnabled: Boolean
                get() {
                        if (isBackgroundNetworkRestricted()) {
                                return false
                        }
                        val policy = NetworkPolicy.from(
                                prefs.getString(KEY_PAGES_PRELOAD, null),
                                NetworkPolicy.NON_METERED,
                        )
                        return policy.isNetworkAllowed(connectivityManager)
                }

        val is32BitColorsEnabled: Boolean
                get() = prefs.getBoolean(KEY_32BIT_COLOR, false)

        val isDiscordRpcEnabled: Boolean
                get() = prefs.getBoolean(KEY_DISCORD_RPC, false)

        val isDiscordRpcSkipNsfw: Boolean
                get() = prefs.getBoolean(KEY_DISCORD_RPC_SKIP_NSFW, false)

        var discordToken: String?
                get() = prefs.getString(KEY_DISCORD_TOKEN, null)?.trim()?.nullIfEmpty()
                set(value) = prefs.edit { putString(KEY_DISCORD_TOKEN, value?.nullIfEmpty()) }

        val isPeriodicalBackupEnabled: Boolean
                get() = prefs.getBoolean(KEY_BACKUP_PERIODICAL_ENABLED, false)

        val periodicalBackupFrequency: Float
                get() = prefs.getString(KEY_BACKUP_PERIODICAL_FREQUENCY, null)?.toFloatOrNull() ?: 7f

        val periodicalBackupFrequencyMillis: Long
                get() = (TimeUnit.DAYS.toMillis(1) * periodicalBackupFrequency).toLong()

        val periodicalBackupMaxCount: Int
                get() = if (prefs.getBoolean(KEY_BACKUP_PERIODICAL_TRIM, true)) {
                        prefs.getInt(KEY_BACKUP_PERIODICAL_COUNT, 10)
                } else {
                        Int.MAX_VALUE
                }

        var periodicalBackupDirectory: Uri?
                get() = prefs.getString(KEY_BACKUP_PERIODICAL_OUTPUT, null)?.toUriOrNull()
                set(value) = prefs.edit { putString(KEY_BACKUP_PERIODICAL_OUTPUT, value?.toString()) }

        val isBackupTelegramUploadEnabled: Boolean
                get() = prefs.getBoolean(KEY_BACKUP_TG_ENABLED, false)

        val backupTelegramChatId: String?
                get() = prefs.getString(KEY_BACKUP_TG_CHAT, null)?.nullIfEmpty()

        val isReadingTimeEstimationEnabled: Boolean
                get() = prefs.getBoolean(KEY_READING_TIME, true)

        val isPagesSavingAskEnabled: Boolean
                get() = prefs.getBoolean(KEY_PAGES_SAVE_ASK, true)

        val isStatsEnabled: Boolean
                get() = prefs.getBoolean(KEY_STATS_ENABLED, false)

        var isCrashAnalyticsEnabled: Boolean
                get() = prefs.getBoolean(KEY_CRASH_ANALYTICS_ENABLED, false)
                set(value) = prefs.edit { putBoolean(KEY_CRASH_ANALYTICS_ENABLED, value) }

        var isCrashConsentShown: Boolean
                get() = prefs.getBoolean(KEY_CRASH_CONSENT_SHOWN, false)
                set(value) = prefs.edit { putBoolean(KEY_CRASH_CONSENT_SHOWN, value) }

        var gitHubMirror: GitHubMirror
                get() = prefs.getEnumValue(KEY_GITHUB_MIRROR, GitHubMirror.KEIYOUSHI)
                set(value) = prefs.edit { putEnumValue(KEY_GITHUB_MIRROR, value) }

        val isAutoLocalChaptersCleanupEnabled: Boolean
                get() = prefs.getBoolean(KEY_CHAPTERS_CLEAR_AUTO, false)

        fun isPagesCropEnabled(mode: ReaderMode): Boolean {
                val rawValue = prefs.getStringSet(KEY_READER_CROP, emptySet())
                if (rawValue.isNullOrEmpty()) {
                        return false
                }
                val needle = if (mode == ReaderMode.WEBTOON) READER_CROP_WEBTOON else READER_CROP_PAGED
                return needle.toString() in rawValue
        }

        fun isTipEnabled(tip: String): Boolean {
                return prefs.getStringSet(KEY_TIPS_CLOSED, emptySet())?.contains(tip) != true
        }

        fun closeTip(tip: String) {
                val closedTips = prefs.getStringSet(KEY_TIPS_CLOSED, emptySet()).orEmpty()
                if (tip in closedTips) {
                        return
                }
                prefs.edit { putStringSet(KEY_TIPS_CLOSED, closedTips + tip) }
        }

        fun isIncognitoModeEnabled(isNsfw: Boolean): Boolean {
                return isIncognitoModeEnabled || (isNsfw && incognitoModeForNsfw == TriStateOption.ENABLED)
        }

        fun getPagesSaveDir(context: Context): DocumentFile? =
                prefs.getString(KEY_PAGES_SAVE_DIR, null)?.toUriOrNull()?.let {
                        DocumentFile.fromTreeUri(context, it)?.takeIf { it.canWrite() }
                }

        fun setPagesSaveDir(uri: Uri?) {
                prefs.edit { putString(KEY_PAGES_SAVE_DIR, uri?.toString()) }
        }

        fun getMangaListBadges(): Int {
                val raw = prefs.getStringSet(KEY_MANGA_LIST_BADGES, mangaListBadgesDefault).orEmpty()
                var result = 0
                for (item in raw) {
                        result = result or item.toInt()
                }
                return result
        }

        fun subscribe(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
                prefs.registerOnSharedPreferenceChangeListener(listener)
        }

        fun unsubscribe(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
                prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }

        fun observeChanges() = prefs.observeChanges()

        fun observe(vararg keys: String): Flow<String?> = prefs.observeChanges()
                .filter { key -> key == null || key in keys }
                .onStart { emit(null) }
                .flowOn(Dispatchers.IO)

        fun getAllValues(): Map<String, *> = prefs.all

        fun upsertAll(m: Map<String, *>) = prefs.edit {
                clear()
                putAll(m)
        }

        private fun isBackgroundNetworkRestricted(): Boolean {
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        connectivityManager.restrictBackgroundStatus == ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED
                } else {
                        false
                }
        }

        companion object {

                const val TRACK_HISTORY = "history"
                const val TRACK_FAVOURITES = "favourites"

                const val KEY_ADBLOCK = "adblock"
                const val KEY_LIST_MODE = "list_mode_2"
                const val KEY_LIST_MODE_HISTORY = "list_mode_history"
                const val KEY_LIST_MODE_FAVORITES = "list_mode_favorites"
                const val KEY_LIST_MODE_SUGGESTIONS = "list_mode_suggestions"
                const val KEY_THEME = "theme"
                const val KEY_COLOR_THEME = "color_theme"
                const val KEY_UI_INTERFACE = "ui_interface"
                const val KEY_HOME_DASHBOARD_SECTIONS = "home_dashboard_sections"
                const val KEY_HOME_DASHBOARD_ORDER = "home_dashboard_order"
                const val KEY_HOME_QUICK_ACCESS_ORDER = "home_quick_access_order"
                const val KEY_HOME_QUICK_ACCESS_COMPACT = "home_quick_access_compact"
                const val KEY_HOME_RECENT_MANGA_COMPACT = "home_recent_manga_compact"
                const val KEY_HOME_BANNER_ANIMATIONS = "home_banner_animations"
                const val KEY_HOME_BANNER_BLUR_INTENSITY = "home_banner_blur_intensity"
                const val KEY_HOME_BANNER_ANIMATION_SPEED = "home_banner_animation_speed"
                const val KEY_HOME_BANNER_ROTATION_INTERVAL = "home_banner_rotation_interval"
                const val KEY_DETAILS_BACKGROUND_BRIGHTNESS = "details_background_brightness"
                const val KEY_DETAILS_BACKGROUND_BLUR_INTENSITY = "details_background_blur_intensity"
                const val KEY_DETAILS_BACKGROUND_ANIMATION_SPEED = "details_background_animation_speed"
                const val KEY_HOME_WELCOME_HEADER_VISIBLE = "home_welcome_header_visible"
                const val KEY_HOME_MOON_COMPANION_ENABLED = "home_moon_companion_enabled"
                const val KEY_THEME_AMOLED = "amoled_theme"
                const val KEY_OFFLINE_DISABLED = "no_offline"
                const val KEY_PAGES_CACHE_CLEAR = "pages_cache_clear"
                const val KEY_HTTP_CACHE_CLEAR = "http_cache_clear"
                const val KEY_COOKIES_CLEAR = "cookies_clear"
                const val KEY_CHAPTERS_CLEAR = "chapters_clear"
                const val KEY_CHAPTERS_CLEAR_AUTO = "chapters_clear_auto"
                const val KEY_THUMBS_CACHE_CLEAR = "thumbs_cache_clear"
                const val KEY_SEARCH_HISTORY_CLEAR = "search_history_clear"
                const val KEY_UPDATES_FEED_CLEAR = "updates_feed_clear"
                const val KEY_GRID_SIZE = "grid_size"
                const val KEY_GRID_SIZE_PAGES = "grid_size_pages"
                const val KEY_COVER_ALPHA = "cover_alpha"
                const val KEY_COVER_BACKGROUND_ALPHA = "cover_background_alpha"
                const val KEY_REMOTE_SOURCES = "remote_sources"
                const val KEY_LOCAL_STORAGE = "local_storage"
                const val KEY_READER_DOUBLE_PAGES = "reader_double_pages"
                const val KEY_READER_DOUBLE_PAGES_SENSITIVITY = "reader_double_pages_sensitivity_2"
                const val KEY_READER_DOUBLE_FOLDABLE = "reader_double_foldable"
                const val KEY_READER_ZOOM_BUTTONS = "reader_zoom_buttons"
                const val KEY_READER_CONTROL_LTR = "reader_taps_ltr"
                const val KEY_READER_NAVIGATION_INVERTED = "reader_navigation_inverted"
                const val KEY_READER_CONTROLS_OPACITY = "reader_controls_opacity"
                const val KEY_READER_TRANSPARENT = "reader_transparent_controls"
                const val KEY_READER_FULLSCREEN = "reader_fullscreen"
                const val KEY_READER_KEEP_SYSTEM_BARS_HIDDEN = "reader_keep_system_bars_hidden"
                const val KEY_READER_VOLUME_BUTTONS = "reader_volume_buttons"
                const val KEY_READER_ORIENTATION = "reader_orientation"
                const val KEY_TRACKER_ENABLED = "tracker_enabled"
                const val KEY_TRACKER_WIFI_ONLY = "tracker_wifi"
                const val KEY_TRACKER_FREQUENCY = "tracker_freq"
                const val KEY_TRACKER_CHECK_HOURS = "tracker_check_hours"
                const val KEY_APP_UPDATE_CHECK_HOURS = "app_update_check_hours"
                const val KEY_TRACK_SOURCES = "track_sources"
                const val KEY_TRACK_CATEGORIES = "track_categories"
                const val KEY_TRACK_WARNING = "track_warning"
                const val KEY_TRACKER_NOTIFICATIONS = "tracker_notifications"
                const val KEY_TRACKER_NO_NSFW = "tracker_no_nsfw"
                const val KEY_TRACKER_DOWNLOAD = "tracker_download"
                const val KEY_NOTIFICATIONS_SETTINGS = "notifications_settings"
                const val KEY_NOTIFICATIONS_SOUND = "notifications_sound"
                const val KEY_NOTIFICATIONS_VIBRATE = "notifications_vibrate"
                const val KEY_NOTIFICATIONS_LIGHT = "notifications_light"
                const val KEY_NOTIFICATIONS_INFO = "tracker_notifications_info"
                const val KEY_READER_ANIMATION = "reader_animation2"
                const val KEY_READER_CONTROLS = "reader_controls"
                const val KEY_MOONLIGHT_READER_LAYOUT = "moonlight_reader_layout"
                const val KEY_READER_MODE = "reader_mode"
                const val KEY_READER_MODE_DETECT = "reader_mode_detect"
                const val KEY_READER_CROP = "reader_crop"
                const val KEY_APP_PASSWORD = "app_password"
                const val KEY_APP_PASSWORD_NUMERIC = "app_password_num"
                const val KEY_PROTECT_APP = "protect_app"
                const val KEY_PROTECT_APP_BIOMETRIC = "protect_app_bio"
                const val KEY_ZOOM_MODE = "zoom_mode"
                const val KEY_BACKUP = "backup"
                const val KEY_RESTORE = "restore"
                const val KEY_BACKUP_PERIODICAL_ENABLED = "backup_periodic"
                const val KEY_BACKUP_PERIODICAL_FREQUENCY = "backup_periodic_freq"
                const val KEY_BACKUP_PERIODICAL_TRIM = "backup_periodic_trim"
                const val KEY_BACKUP_PERIODICAL_COUNT = "backup_periodic_count"
                const val KEY_BACKUP_PERIODICAL_OUTPUT = "backup_periodic_output"
                const val KEY_BACKUP_PERIODICAL_LAST = "backup_periodic_last"
                const val KEY_HISTORY_GROUPING = "history_grouping"
                const val KEY_UPDATED_GROUPING = "updated_grouping"
                const val KEY_PROGRESS_INDICATORS = "progress_indicators"
                const val KEY_REVERSE_CHAPTERS = "reverse_chapters"
                const val KEY_GRID_VIEW_CHAPTERS = "grid_view_chapters"
                const val KEY_INCOGNITO_NSFW = "incognito_nsfw"
                private const val KEY_INCOGNITO_MANGA_PREFIX = "incognito_manga_"

                fun mangaIncognitoKey(mangaId: Long) = KEY_INCOGNITO_MANGA_PREFIX + mangaId
                const val KEY_DEVELOPER_MODE = "developer_mode"
                const val KEY_PAGES_NUMBERS = "pages_numbers"
                const val KEY_SCREENSHOTS_POLICY = "screenshots_policy"
                const val KEY_PAGES_PRELOAD = "pages_preload"
                const val KEY_SUGGESTIONS = "suggestions"
                const val KEY_SUGGESTIONS_WIFI_ONLY = "suggestions_wifi"
                const val KEY_SUGGESTIONS_EXCLUDE_NSFW = "suggestions_exclude_nsfw"
                const val KEY_SUGGESTIONS_EXCLUDE_TAGS = "suggestions_exclude_tags"
                const val KEY_SUGGESTIONS_DISABLED_SOURCES = "suggestions_disabled_sources"
                const val KEY_SUGGESTIONS_NOTIFICATIONS = "suggestions_notifications"
                const val KEY_SHIKIMORI = "shikimori"
                const val KEY_ANILIST = "anilist"
                const val KEY_MAL = "mal"
                const val KEY_KITSU = "kitsu"
                const val KEY_DOWNLOADS_METERED_NETWORK = "downloads_metered_network"
                const val KEY_DOWNLOADS_FORMAT = "downloads_format"
                const val KEY_ALL_FAVOURITES_VISIBLE = "all_favourites_visible"
                const val KEY_DOH = "doh"
                const val KEY_EXIT_CONFIRM = "exit_confirm"
                const val KEY_INCOGNITO_MODE = "incognito"
                const val KEY_READER_MULTITASK = "reader_multitask"
                const val KEY_SYNC = "sync"
                const val KEY_SYNC_SETTINGS = "sync_settings"
                const val KEY_READER_BAR = "reader_bar"
                const val KEY_READER_BAR_TRANSPARENT = "reader_bar_transparent"
                const val KEY_READER_CHAPTER_TOAST = "reader_chapter_toast"
                const val KEY_READER_BACKGROUND = "reader_background"
                const val KEY_READER_SCREEN_ON = "reader_screen_on"
                const val KEY_READER_HAPTIC = "reader_haptic"
                const val KEY_SHORTCUTS = "dynamic_shortcuts"
                const val KEY_READER_TAP_ACTIONS = "reader_tap_actions"
                const val KEY_READER_OPTIMIZE = "reader_optimize"
                const val KEY_LOCAL_LIST_ORDER = "local_order"
                const val KEY_HISTORY_ORDER = "history_order"
                const val KEY_FAVORITES_ORDER = "fav_order"
                const val KEY_WEBTOON_GAPS = "webtoon_gaps"
                const val KEY_WEBTOON_ZOOM = "webtoon_zoom"
                const val KEY_WEBTOON_ZOOM_OUT = "webtoon_zoom_out"
                const val KEY_WEBTOON_PULL_GESTURE = "webtoon_pull_gesture"
                const val KEY_PREFETCH_CONTENT = "prefetch_content"
                const val KEY_APP_LOCALE = "app_locale"
                const val KEY_SOURCES_GRID = "sources_grid"
                const val KEY_UPDATES_UNSTABLE = "updates_unstable"
                const val KEY_TIPS_CLOSED = "tips_closed"
                const val KEY_SSL_BYPASS = "ssl_bypass"
                const val KEY_READER_AUTOSCROLL_SPEED = "as_speed"
                const val KEY_READER_AUTOSCROLL_FAB = "as_fab"
                const val KEY_MIRROR_SWITCHING = "mirror_switching"
                const val KEY_PROXY = "proxy"
                const val KEY_PROXY_TYPE = "proxy_type_2"
                const val KEY_PROXY_ADDRESS = "proxy_address"
                const val KEY_PROXY_PORT = "proxy_port"
                const val KEY_PROXY_AUTH = "proxy_auth"
                const val KEY_PROXY_LOGIN = "proxy_login"
                const val KEY_PROXY_PASSWORD = "proxy_password"
                const val KEY_IMAGES_PROXY = "images_proxy_2"
                const val KEY_LOCAL_MANGA_DIRS = "local_manga_dirs"
                const val KEY_LOCAL_NOVEL_DIRS = "local_novel_dirs"
                const val KEY_APP_MODE = "app_mode"
                const val KEY_DISABLE_NSFW = "no_nsfw"
                const val KEY_RELATED_MANGA = "related_manga"
                const val KEY_NAV_MAIN = "nav_main"
                const val KEY_NAV_LABELS = "nav_labels"
                const val KEY_NAV_PINNED = "nav_pinned"
                const val KEY_APP_FULLSCREEN = "app_fullscreen"
                const val KEY_CONTINUE_BUTTON_ALPHA = "continue_button_alpha"
                const val KEY_TRANSPARENT_CONTINUE_BUTTON = "transparent_continue_button"
                const val KEY_NAV_BAR_ALPHA = "nav_bar_alpha"
                const val KEY_SEARCH_BAR_ALPHA = "search_bar_alpha"
                const val KEY_TRANSPARENT_NAV_BAR = "transparent_nav_bar"
                const val KEY_TRANSPARENT_SEARCH_BAR = "transparent_search_bar"
                const val KEY_THEME_ADAPTIVE_GLASS_BARS = "theme_adaptive_glass_bars"
                const val KEY_ADAPTIVE_NAV_BAR_FILL_OPACITY = "adaptive_nav_bar_fill_opacity"
                const val KEY_GLASSY_EXPLORE_BUTTONS = "glassy_explore_buttons"
                const val KEY_THEME_ADAPTIVE_EXPLORE_BUTTONS = "theme_adaptive_explore_buttons"
                const val KEY_THEME_ADAPTIVE_EXPLORE_BUTTON_CONTENT = "theme_adaptive_explore_button_content"
                const val KEY_TRANSPARENT_EXPLORE_BUTTONS = "transparent_explore_buttons"
                const val KEY_THEME_ADAPTIVE_TOP_DOWNLOADS = "theme_adaptive_top_downloads"
                const val KEY_THEME_ADAPTIVE_TOP_INCOGNITO = "theme_adaptive_top_incognito"
                const val KEY_THEME_ADAPTIVE_TOP_SETTINGS = "theme_adaptive_top_settings"
                const val KEY_THEME_ADAPTIVE_TOP_DOWNLOADS_CONTENT = "theme_adaptive_top_downloads_content"
                const val KEY_THEME_ADAPTIVE_TOP_INCOGNITO_CONTENT = "theme_adaptive_top_incognito_content"
                const val KEY_THEME_ADAPTIVE_TOP_SETTINGS_CONTENT = "theme_adaptive_top_settings_content"
                const val KEY_THEME_ADAPTIVE_QUICK_FILTERS = "theme_adaptive_quick_filters"
                const val KEY_THEME_ADAPTIVE_QUICK_FILTER_CONTENT = "theme_adaptive_quick_filter_content"
                const val KEY_TRANSPARENT_QUICK_FILTERS = "transparent_quick_filters"
                const val KEY_GLASSY_QUICK_FILTERS = "glassy_quick_filters"
                  const val KEY_NAV_BAR_BLUR = "nav_bar_blur"
                const val KEY_NAV_BAR_BLUR_ENABLED = "nav_bar_blur_enabled"
                const val KEY_NAV_BAR_BLUR_TINT = "nav_bar_blur_tint"
                const val KEY_BLUR_FPS = "blur_fps"
                const val KEY_BLUR_CAPTURE_QUALITY = "blur_capture_quality"
                const val KEY_BLUR_SKIP_IDLE = "blur_skip_idle"
                const val KEY_PERFORMANCE_MODE = "performance_mode"
                const val KEY_BG_BLUR_INTENSITY = "bg_blur_intensity"
                const val KEY_HISTORY_BG_SOURCE = "history_bg_source"
                const val KEY_HISTORY_BG_ENABLED = "history_bg_enabled"
                const val HISTORY_BG_MANGA_COVER = "manga_cover"
                const val HISTORY_BG_ANILIST = "anilist"
                const val HISTORY_BG_MAL = "mal"
                const val HISTORY_BG_KITSU = "kitsu"
                const val HISTORY_BG_SHIKIMORI = "shikimori"
                const val KEY_FAVOURITES_BG_ENABLED = "favourites_bg_enabled"
                const val KEY_FEED_BG_ENABLED = "feed_bg_enabled"
                const val KEY_EXPLORE_BG_ENABLED = "explore_bg_enabled"
                const val KEY_MAIN_FAB = "main_fab"
                const val KEY_32BIT_COLOR = "enhanced_colors"
                const val KEY_SOURCES_ORDER = "sources_sort_order"
                const val KEY_SOURCES_CATALOG = "sources_catalog"
                const val KEY_EXTENSION_DOWNLOADER = "extension_downloader"
                const val KEY_CF_BRIGHTNESS = "cf_brightness"
                const val KEY_CF_CONTRAST = "cf_contrast"
                const val KEY_CF_INVERTED = "cf_inverted"
                const val KEY_CF_GRAYSCALE = "cf_grayscale"
                const val KEY_CF_BOOK = "cf_book"
                const val KEY_PAGES_TAB = "pages_tab"
                const val KEY_DETAILS_TAB = "details_tab"
                const val KEY_DETAILS_LAST_TAB = "details_last_tab"
                const val KEY_READING_TIME = "reading_time"
                const val KEY_PAGES_SAVE_DIR = "pages_dir"
                const val KEY_PAGES_SAVE_ASK = "pages_dir_ask"
                const val KEY_STATS_ENABLED = "stats_on"
                const val KEY_FEED_HEADER = "feed_header"
                const val KEY_SEARCH_SUGGESTION_TYPES = "search_suggest_types"
                const val KEY_SOURCES_VERSION = "sources_version"
                const val KEY_SOURCES_ENABLED_ALL = "sources_enabled_all"
                const val KEY_SOURCES_LANGUAGE_FILTER = "sources_language_filter"
                const val KEY_QUICK_FILTER = "quick_filter"
                const val KEY_COLLAPSE_DESCRIPTION = "description_collapse"
                const val KEY_BACKUP_TG_ENABLED = "backup_periodic_tg_enabled"
                const val KEY_BACKUP_TG_CHAT = "backup_periodic_tg_chat_id"
                const val KEY_MANGA_LIST_BADGES = "manga_list_badges"
                const val KEY_DISCORD_RPC = "discord_rpc"
                const val KEY_DISCORD_RPC_SKIP_NSFW = "discord_rpc_skip_nsfw"
                const val KEY_DISCORD_TOKEN = "discord_token"
                const val KEY_PARSERS_AUTO_UPDATE = "parsers_auto_update"
                const val KEY_CRASH_ANALYTICS_ENABLED = "crash_analytics_enabled"
                const val KEY_CRASH_CONSENT_SHOWN = "crash_consent_shown"
                const val KEY_GITHUB_MIRROR = "github_mirror"

                private val HOME_DASHBOARD_ORDER_KEYS = setOf("continue_reading", "recent_manga", "quick_access")
                private val DEFAULT_HOME_DASHBOARD_ORDER = listOf("continue_reading", "recent_manga", "quick_access")
                private val HOME_QUICK_ACCESS_KEYS = setOf("explore", "library", "history", "bookmarks", "downloads")
                private val DEFAULT_HOME_QUICK_ACCESS_ORDER = listOf("explore", "library", "history", "bookmarks", "downloads")

                private val DEFAULT_HOME_DASHBOARD_SECTIONS = setOf(
                        "continue_reading",
                        "recent_manga",
                        "explore",
                        "library",
                        "history",
                        "bookmarks",
                        "downloads",
                )

                // keys for non-persistent preferences
                const val KEY_APP_VERSION = "app_version"
                const val KEY_IGNORE_DOZE = "ignore_dose"
                const val KEY_TRACKER_DEBUG = "tracker_debug"
                const val KEY_LINK_WEBLATE = "about_app_translation"
                const val KEY_LINK_TELEGRAM = "about_telegram"
                const val KEY_LINK_DISCORD = "about_discord"
                const val KEY_LINK_GITHUB = "about_github"
                const val KEY_LINK_MANUAL = "about_help"
                const val KEY_PROXY_TEST = "proxy_test"
                const val KEY_OPEN_BROWSER = "open_browser"
                const val KEY_HANDLE_LINKS = "handle_links"
                const val KEY_BACKUP_TG = "backup_periodic_tg"
                const val KEY_BACKUP_TG_OPEN = "backup_periodic_tg_open"
                const val KEY_BACKUP_TG_TEST = "backup_periodic_tg_test"
                const val KEY_CLEAR_MANGA_DATA = "manga_data_clear"
                const val KEY_STORAGE_USAGE = "storage_usage"
                const val KEY_WEBVIEW_CLEAR = "webview_clear"

                // old keys are for migration only
                private const val KEY_IMAGES_PROXY_OLD = "images_proxy"

                // values
                private const val READER_CROP_PAGED = 1
                private const val READER_CROP_WEBTOON = 2
        }
}
