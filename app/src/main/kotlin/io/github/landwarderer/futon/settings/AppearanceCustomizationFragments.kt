package io.github.landwarderer.futon.settings

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.ui.BasePreferenceFragment
import io.github.landwarderer.futon.settings.utils.PercentSummaryProvider

@AndroidEntryPoint
class AppearanceNavigationSettingsFragment :
    BasePreferenceFragment(R.string.appearance_navigation_search) {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResource(R.xml.pref_appearance_navigation)
        findPreference<io.github.landwarderer.futon.settings.utils.SliderPreference>("nav_bar_alpha")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<io.github.landwarderer.futon.settings.utils.SliderPreference>("search_bar_alpha")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<io.github.landwarderer.futon.settings.utils.SliderPreference>("adaptive_nav_bar_fill_opacity")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<io.github.landwarderer.futon.settings.utils.SliderPreference>("nav_bar_blur")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<io.github.landwarderer.futon.settings.utils.SliderPreference>("nav_bar_blur_tint")
            ?.summaryProvider = PercentSummaryProvider()
        findPreference<io.github.landwarderer.futon.settings.utils.SliderPreference>("continue_button_alpha")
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

