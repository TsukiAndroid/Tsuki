package io.github.landwarderer.futon.settings

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.util.TypedValue
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.ListPreference
import androidx.preference.MultiSelectListPreference
import androidx.preference.Preference
import androidx.preference.TwoStatePreference
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.os.AppShortcutManager
import io.github.landwarderer.futon.core.prefs.AppSettings
import io.github.landwarderer.futon.core.ui.dialog.applyMoonlightDialogStyle
import io.github.landwarderer.futon.core.prefs.ListMode
import io.github.landwarderer.futon.core.prefs.ProgressIndicatorMode
import io.github.landwarderer.futon.core.prefs.ScreenshotsPolicy
import io.github.landwarderer.futon.core.prefs.SearchSuggestionType
import io.github.landwarderer.futon.core.prefs.TriStateOption
import io.github.landwarderer.futon.core.ui.BasePreferenceFragment
import io.github.landwarderer.futon.core.ui.util.ActivityRecreationHandle
import io.github.landwarderer.futon.core.util.LocaleComparator
import io.github.landwarderer.futon.core.util.ext.getLocalesConfig
import io.github.landwarderer.futon.core.util.ext.postDelayed
import io.github.landwarderer.futon.core.util.ext.setDefaultValueCompat
import io.github.landwarderer.futon.core.util.ext.sortedWithSafe
import io.github.landwarderer.futon.core.util.ext.toList
import org.koitharu.kotatsu.parsers.util.mapToSet
import org.koitharu.kotatsu.parsers.util.names
import org.koitharu.kotatsu.parsers.util.toTitleCase
import io.github.landwarderer.futon.settings.protect.ProtectSetupActivity
import io.github.landwarderer.futon.settings.utils.ActivityListPreference
import io.github.landwarderer.futon.settings.utils.MultiSummaryProvider
import io.github.landwarderer.futon.settings.utils.PercentSummaryProvider
import io.github.landwarderer.futon.settings.utils.SliderPreference
import javax.inject.Inject

@AndroidEntryPoint
class AppearanceSettingsFragment :
    BasePreferenceFragment(R.string.appearance),
    SharedPreferences.OnSharedPreferenceChangeListener {

    @Inject
    lateinit var activityRecreationHandle: ActivityRecreationHandle

    @Inject
    lateinit var appShortcutManager: AppShortcutManager

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResource(R.xml.pref_appearance)
        findPreference<SliderPreference>(AppSettings.KEY_COVER_ALPHA)?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>(AppSettings.KEY_GRID_SIZE)?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>(AppSettings.KEY_NAV_BAR_ALPHA)?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>(AppSettings.KEY_SEARCH_BAR_ALPHA)?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>(AppSettings.KEY_NAV_BAR_BLUR)?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>(AppSettings.KEY_NAV_BAR_BLUR_TINT)?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>(AppSettings.KEY_HOME_BANNER_BLUR_INTENSITY)?.summaryProvider =
            Preference.SummaryProvider<SliderPreference> { pref ->
                getString(R.string.home_banner_blur_intensity_value, getString(R.string.home_banner_blur_intensity_summary), pref.value)
            }
        findPreference<SliderPreference>(AppSettings.KEY_HOME_BANNER_ANIMATION_SPEED)?.summaryProvider =
            Preference.SummaryProvider<SliderPreference> { pref ->
                getString(R.string.home_banner_animation_speed_value, getString(R.string.home_banner_animation_speed_summary), pref.value)
            }
        findPreference<SliderPreference>(AppSettings.KEY_HOME_BANNER_ROTATION_INTERVAL)?.summaryProvider =
            Preference.SummaryProvider<SliderPreference> { pref ->
                getString(R.string.home_banner_rotation_interval_value, getString(R.string.home_banner_rotation_interval_summary), pref.value)
            }
        findPreference<SliderPreference>(AppSettings.KEY_DETAILS_BACKGROUND_BRIGHTNESS)?.summaryProvider =
            Preference.SummaryProvider<SliderPreference> { pref ->
                getString(R.string.details_background_brightness_value, getString(R.string.details_background_brightness_summary), pref.value)
            }
        findPreference<SliderPreference>(AppSettings.KEY_DETAILS_BACKGROUND_BLUR_INTENSITY)?.summaryProvider =
            Preference.SummaryProvider<SliderPreference> { pref ->
                getString(R.string.details_background_blur_value, getString(R.string.details_background_blur_summary), pref.value)
            }
        findPreference<SliderPreference>(AppSettings.KEY_DETAILS_BACKGROUND_ANIMATION_SPEED)?.summaryProvider =
            Preference.SummaryProvider<SliderPreference> { pref ->
                getString(R.string.details_background_animation_speed_value, getString(R.string.details_background_animation_speed_summary), pref.value)
            }
        findPreference<ListPreference>(AppSettings.KEY_LIST_MODE)?.run {
            entryValues = ListMode.entries.names()
            setDefaultValueCompat(ListMode.GRID.name)
        }
        findPreference<ListPreference>(AppSettings.KEY_PROGRESS_INDICATORS)?.run {
            entryValues = ProgressIndicatorMode.entries.names()
            setDefaultValueCompat(ProgressIndicatorMode.PERCENT_READ.name)
        }
        findPreference<ActivityListPreference>(AppSettings.KEY_APP_LOCALE)?.run {
            initLocalePicker(this)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                activityIntent = Intent(
                    Settings.ACTION_APP_LOCALE_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                )
            }
            summaryProvider = Preference.SummaryProvider<ActivityListPreference> {
                val locale = AppCompatDelegate.getApplicationLocales().get(0)
                locale?.getDisplayName(locale)?.toTitleCase(locale) ?: getString(R.string.follow_system)
            }
            setDefaultValueCompat("")
        }
        findPreference<MultiSelectListPreference>(AppSettings.KEY_MANGA_LIST_BADGES)?.run {
            summaryProvider = MultiSummaryProvider(R.string.none)
        }
        findPreference<Preference>(AppSettings.KEY_SHORTCUTS)?.isVisible =
            appShortcutManager.isDynamicShortcutsAvailable()
        findPreference<TwoStatePreference>(AppSettings.KEY_PROTECT_APP)
            ?.isChecked = !settings.appPassword.isNullOrEmpty()
        findPreference<ListPreference>(AppSettings.KEY_SCREENSHOTS_POLICY)?.run {
            entryValues = ScreenshotsPolicy.entries.names()
            setDefaultValueCompat(ScreenshotsPolicy.ALLOW.name)
        }
        findPreference<MultiSelectListPreference>(AppSettings.KEY_SEARCH_SUGGESTION_TYPES)?.let { pref ->
            pref.entryValues = SearchSuggestionType.entries.names()
            pref.entries = SearchSuggestionType.entries.map { pref.context.getString(it.titleResId) }.toTypedArray()
            pref.summaryProvider = MultiSummaryProvider(R.string.none)
            pref.values = settings.searchSuggestionTypes.mapToSet { it.name }
        }
        findPreference<MultiSelectListPreference>(AppSettings.KEY_HOME_DASHBOARD_SECTIONS)?.run {
            values = settings.homeDashboardSections
            summaryProvider = MultiSummaryProvider(R.string.none)
        }
        findPreference<Preference>(AppSettings.KEY_HOME_DASHBOARD_ORDER)?.summary = dashboardOrderSummary()
        findPreference<Preference>(AppSettings.KEY_HOME_QUICK_ACCESS_ORDER)?.summary = quickAccessOrderSummary()
        updateMoonlightHomePreferenceVisibility()
        bindNavSummary()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        settings.subscribe(this)
    }

    override fun onDestroyView() {
        settings.unsubscribe(this)
        super.onDestroyView()
    }

    override fun onSharedPreferenceChanged(prefs: SharedPreferences?, key: String?) {
        when (key) {
            AppSettings.KEY_THEME -> {
                AppCompatDelegate.setDefaultNightMode(settings.theme)
            }

            AppSettings.KEY_COLOR_THEME,
            AppSettings.KEY_THEME_AMOLED -> {
                postRestart()
            }

            AppSettings.KEY_UI_INTERFACE -> {
                updateMoonlightHomePreferenceVisibility()
                postRestart()
            }

            AppSettings.KEY_APP_LOCALE -> {
                AppCompatDelegate.setApplicationLocales(settings.appLocales)
            }

            AppSettings.KEY_NAV_MAIN -> {
                bindNavSummary()
            }

            AppSettings.KEY_APP_PASSWORD -> {
                findPreference<TwoStatePreference>(AppSettings.KEY_PROTECT_APP)
                    ?.isChecked = !settings.appPassword.isNullOrEmpty()
            }
        }
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        return when (preference.key) {
            AppSettings.KEY_HOME_DASHBOARD_ORDER -> {
                showDashboardOrderDialog()
                true
            }

            AppSettings.KEY_HOME_QUICK_ACCESS_ORDER -> {
                showQuickAccessOrderDialog()
                true
            }

            AppSettings.KEY_PROTECT_APP -> {
                val pref = (preference as? TwoStatePreference ?: return false)
                if (pref.isChecked) {
                    pref.isChecked = false
                    startActivity(Intent(preference.context, ProtectSetupActivity::class.java))
                } else {
                    settings.appPassword = null
                }
                true
            }

            else -> super.onPreferenceTreeClick(preference)
        }
    }

    private fun updateMoonlightHomePreferenceVisibility() {
        val isMoonlight = settings.uiInterface == io.github.landwarderer.futon.core.prefs.UiInterface.MOONLIGHT
        findPreference<MultiSelectListPreference>(AppSettings.KEY_HOME_DASHBOARD_SECTIONS)?.isVisible = isMoonlight
        findPreference<Preference>(AppSettings.KEY_HOME_DASHBOARD_ORDER)?.isVisible = isMoonlight
        findPreference<Preference>(AppSettings.KEY_HOME_QUICK_ACCESS_ORDER)?.isVisible = isMoonlight
        findPreference<androidx.preference.SwitchPreferenceCompat>(AppSettings.KEY_HOME_QUICK_ACCESS_COMPACT)?.isVisible = isMoonlight
        findPreference<androidx.preference.SwitchPreferenceCompat>(AppSettings.KEY_HOME_RECENT_MANGA_COMPACT)?.isVisible = isMoonlight
        findPreference<androidx.preference.SwitchPreferenceCompat>(AppSettings.KEY_HOME_WELCOME_HEADER_VISIBLE)?.isVisible = isMoonlight
        findPreference<androidx.preference.SwitchPreferenceCompat>(AppSettings.KEY_HOME_MOON_COMPANION_ENABLED)?.isVisible = isMoonlight
        findPreference<androidx.preference.SwitchPreferenceCompat>(AppSettings.KEY_HOME_BANNER_ANIMATIONS)?.isVisible = isMoonlight
        findPreference<SliderPreference>(AppSettings.KEY_HOME_BANNER_BLUR_INTENSITY)?.isVisible = isMoonlight
        findPreference<SliderPreference>(AppSettings.KEY_HOME_BANNER_ANIMATION_SPEED)?.isVisible = isMoonlight
        findPreference<SliderPreference>(AppSettings.KEY_HOME_BANNER_ROTATION_INTERVAL)?.isVisible = isMoonlight
        findPreference<SliderPreference>(AppSettings.KEY_DETAILS_BACKGROUND_BRIGHTNESS)?.isVisible = isMoonlight
        findPreference<SliderPreference>(AppSettings.KEY_DETAILS_BACKGROUND_BLUR_INTENSITY)?.isVisible = isMoonlight
        findPreference<SliderPreference>(AppSettings.KEY_DETAILS_BACKGROUND_ANIMATION_SPEED)?.isVisible = isMoonlight
        findPreference<Preference>("details_background_settings")?.isVisible = isMoonlight
    }

    private fun postRestart() {
        viewLifecycleOwner.lifecycle.postDelayed(400) {
            activityRecreationHandle.recreateAll()
        }
    }

    private fun initLocalePicker(preference: ListPreference) {
        val locales = preference.context.getLocalesConfig()
            .toList()
            .sortedWithSafe(LocaleComparator())
        preference.entries = Array(locales.size + 1) { i ->
            if (i == 0) {
                getString(R.string.follow_system)
            } else {
                val lc = locales[i - 1]
                lc.getDisplayName(lc).toTitleCase(lc)
            }
        }
        preference.entryValues = Array(locales.size + 1) { i ->
            if (i == 0) {
                ""
            } else {
                locales[i - 1].toLanguageTag()
            }
        }
    }

    private fun dashboardOrderSummary(): String = settings.homeDashboardOrder.joinToString("  →  ") { key ->
        getString(when (key) {
            "continue_reading" -> R.string.home_section_continue
            "recent_manga" -> R.string.home_section_recent
            else -> R.string.home_section_quick_access
        })
    }

    private fun showDashboardOrderDialog() {
        val order = settings.homeDashboardOrder.toMutableList()
        val labels = mapOf(
            "continue_reading" to R.string.home_section_continue,
            "recent_manga" to R.string.home_section_recent,
            "quick_access" to R.string.home_section_quick_access,
        )
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
        fun renderRows() {
            container.removeAllViews()
            order.forEachIndexed { index, key ->
                val row = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(0, dp(6), 0, dp(6))
                }
                val label = TextView(requireContext()).apply {
                    text = getString(labels.getValue(key))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                    setTextColor(com.google.android.material.color.MaterialColors.getColor(container, com.google.android.material.R.attr.colorOnSurface))
                }
                row.addView(label, LinearLayout.LayoutParams(0, dp(48), 1f))
                row.addView(Button(requireContext()).apply {
                    text = "↑"
                    contentDescription = getString(R.string.move_up)
                    isEnabled = index > 0
                    setOnClickListener {
                        val item = order.removeAt(index)
                        order.add(index - 1, item)
                        renderRows()
                    }
                })
                row.addView(Button(requireContext()).apply {
                    text = "↓"
                    contentDescription = getString(R.string.move_down)
                    isEnabled = index < order.lastIndex
                    setOnClickListener {
                        val item = order.removeAt(index)
                        order.add(index + 1, item)
                        renderRows()
                    }
                })
                container.addView(row)
            }
        }
        renderRows()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.home_dashboard_order_title)
            .setMessage(R.string.home_dashboard_order_summary)
            .setView(container)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                settings.homeDashboardOrder = order
                findPreference<Preference>(AppSettings.KEY_HOME_DASHBOARD_ORDER)?.summary = dashboardOrderSummary()
            }
            .show().applyMoonlightDialogStyle(
                isMoonlight = settings.uiInterface == io.github.landwarderer.futon.core.prefs.UiInterface.MOONLIGHT,
            )
    }


    private fun quickAccessOrderSummary(): String = settings.homeQuickAccessOrder.joinToString("  →  ") { key ->
        getString(when (key) {
            "explore" -> R.string.home_section_explore
            "library" -> R.string.home_section_library
            "history" -> R.string.home_section_history
            "bookmarks" -> R.string.home_section_bookmarks
            else -> R.string.home_section_downloads
        })
    }

    private fun showQuickAccessOrderDialog() {
        val order = settings.homeQuickAccessOrder.toMutableList()
        val labels = mapOf(
            "explore" to R.string.home_section_explore,
            "library" to R.string.home_section_library,
            "history" to R.string.home_section_history,
            "bookmarks" to R.string.home_section_bookmarks,
            "downloads" to R.string.home_section_downloads,
        )
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
        fun renderRows() {
            container.removeAllViews()
            order.forEachIndexed { index, key ->
                val row = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(0, dp(6), 0, dp(6))
                }
                val label = TextView(requireContext()).apply {
                    text = getString(labels.getValue(key))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                    setTextColor(com.google.android.material.color.MaterialColors.getColor(container, com.google.android.material.R.attr.colorOnSurface))
                }
                row.addView(label, LinearLayout.LayoutParams(0, dp(48), 1f))
                row.addView(Button(requireContext()).apply {
                    text = "↑"
                    contentDescription = getString(R.string.move_up)
                    isEnabled = index > 0
                    setOnClickListener {
                        val item = order.removeAt(index)
                        order.add(index - 1, item)
                        renderRows()
                    }
                })
                row.addView(Button(requireContext()).apply {
                    text = "↓"
                    contentDescription = getString(R.string.move_down)
                    isEnabled = index < order.lastIndex
                    setOnClickListener {
                        val item = order.removeAt(index)
                        order.add(index + 1, item)
                        renderRows()
                    }
                })
                container.addView(row)
            }
        }
        renderRows()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.home_quick_access_order_title)
            .setMessage(R.string.home_quick_access_order_help)
            .setView(container)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                settings.homeQuickAccessOrder = order
                findPreference<Preference>(AppSettings.KEY_HOME_QUICK_ACCESS_ORDER)?.summary = quickAccessOrderSummary()
            }
            .show().applyMoonlightDialogStyle(
                isMoonlight = settings.uiInterface == io.github.landwarderer.futon.core.prefs.UiInterface.MOONLIGHT,
            )
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun bindNavSummary() {
        val pref = findPreference<Preference>(AppSettings.KEY_NAV_MAIN) ?: return
        pref.summary = settings.mainNavItems.joinToString {
            getString(it.title)
        }
    }
}
