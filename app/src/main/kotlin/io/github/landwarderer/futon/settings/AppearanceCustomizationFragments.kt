package io.github.landwarderer.futon.settings

import android.os.Bundle
import androidx.preference.Preference
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.ui.BasePreferenceFragment
import io.github.landwarderer.futon.settings.utils.PercentSummaryProvider
import io.github.landwarderer.futon.settings.utils.SliderPreference

@AndroidEntryPoint
class AppearanceNavigationSettingsFragment :
    BasePreferenceFragment(R.string.appearance_navigation_search) {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResource(R.xml.pref_appearance_navigation)
        findPreference<SliderPreference>("nav_bar_alpha")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>("search_bar_alpha")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>("adaptive_nav_bar_fill_opacity")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>("nav_bar_blur")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>("nav_bar_blur_tint")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<SliderPreference>("continue_button_alpha")
            ?.summaryProvider = PercentSummaryProvider()
    }
}

@AndroidEntryPoint
class AppearanceTabBackgroundSettingsFragment :
    BasePreferenceFragment(R.string.tab_backgrounds) {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResource(R.xml.pref_appearance_tab_backgrounds)
    }
}

@AndroidEntryPoint
class DetailsBackgroundSettingsFragment :
    BasePreferenceFragment(R.string.details_background_settings) {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResource(R.xml.pref_details_background)
        findPreference<SliderPreference>("details_background_brightness")
            ?.summaryProvider = Preference.SummaryProvider<SliderPreference> { pref ->
                getString(
                    R.string.details_background_brightness_value,
                    getString(R.string.details_background_brightness_summary),
                    pref.value,
                )
            }
        findPreference<SliderPreference>("details_background_blur_intensity")
            ?.summaryProvider = Preference.SummaryProvider<SliderPreference> { pref ->
                getString(
                    R.string.details_background_blur_value,
                    getString(R.string.details_background_blur_summary),
                    pref.value,
                )
            }
        findPreference<SliderPreference>("details_background_animation_speed")
            ?.summaryProvider = Preference.SummaryProvider<SliderPreference> { pref ->
                getString(
                    R.string.details_background_animation_speed_value,
                    getString(R.string.details_background_animation_speed_summary),
                    pref.value,
                )
            }
    }
}
