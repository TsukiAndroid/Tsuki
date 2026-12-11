package io.github.landwarderer.futon.settings

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.BuildConfig
import io.github.landwarderer.futon.announcements.data.AnnouncementRepository
import javax.inject.Inject
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.prefs.AppSettings
import io.github.landwarderer.futon.core.ui.BasePreferenceFragment
import io.github.landwarderer.futon.core.util.ext.addMenuProvider
import io.github.landwarderer.futon.core.util.ext.getQuantityStringSafe
import io.github.landwarderer.futon.core.util.ext.observe
import io.github.landwarderer.futon.settings.search.SettingsSearchMenuProvider
import io.github.landwarderer.futon.settings.search.SettingsSearchViewModel

@AndroidEntryPoint
class RootSettingsFragment : BasePreferenceFragment(0) {

        @Inject
        lateinit var announcementRepository: AnnouncementRepository

        private val viewModel: RootSettingsViewModel by viewModels()
        private val activityViewModel: SettingsSearchViewModel by activityViewModels()

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
                addPreferencesFromResource(R.xml.pref_root)
                addPreferencesFromResource(R.xml.pref_root_debug)
                findPreference<Preference>("moonlight_brand")?.isVisible =
                        settings.uiInterface == io.github.landwarderer.futon.core.prefs.UiInterface.MOONLIGHT
                if (settings.uiInterface == io.github.landwarderer.futon.core.prefs.UiInterface.MOONLIGHT) {
                        applyMoonlightSettingsLayout()
                }
                bindPreferenceSummary("appearance", R.string.theme, R.string.list_mode, R.string.language)
                bindPreferenceSummary("reader", R.string.read_mode, R.string.scale_mode, R.string.switch_pages)
                bindPreferenceSummary("network", R.string.storage_usage, R.string.proxy, R.string.prefetch_content)
                bindPreferenceSummary("userdata", R.string.create_or_restore_backup, R.string.periodic_backups)
                bindPreferenceSummary("downloads", R.string.manga_save_location, R.string.downloads_wifi_only)
                bindPreferenceSummary("tracker", R.string.track_sources, R.string.notifications_settings)
                bindPreferenceSummary("services", R.string.suggestions, R.string.sync, R.string.tracking)
                bindPreferenceSummary("privacy", R.string.crash_reporting)
                findPreference<Preference>("about")?.summary = getString(R.string.app_version, BuildConfig.VERSION_NAME)
                // The notice belongs only to legacy installations; hide it in the new app IDs.
                findPreference<Preference>("application_id_migration")?.isVisible =
                        !BuildConfig.APPLICATION_ID.startsWith("app.tsuki")
        }

        private fun applyMoonlightSettingsLayout() {
                findPreference<Preference>("moonlight_brand")?.isVisible = true

                val groups = listOf(
                        R.string.settings_group_personalize to listOf("appearance"),
                        R.string.settings_group_reading to listOf("reader"),
                        R.string.settings_group_sources to listOf("remote_sources", "extensions", "webview_settings"),
                        R.string.settings_group_data to listOf("downloads", "network"),
                        R.string.settings_group_tracking to listOf("announcements", "tracker", "services"),
                        R.string.settings_group_backup to listOf("userdata", "application_id_migration"),
                        R.string.settings_group_privacy to listOf("privacy"),
                        R.string.settings_group_performance to listOf("performance"),
                        R.string.settings_group_about to listOf("about"),
                )
                val screen = preferenceScreen
                groups.forEach { (titleRes, keys) ->
                        val category = PreferenceCategory(requireContext()).apply {
                                title = getString(titleRes)
                        }
                        val entries = keys.mapNotNull { findPreference<Preference>(it) }
                        if (entries.isNotEmpty()) {
                                // A PreferenceGroup must be attached to the screen first so it
                                // inherits the PreferenceManager before child preferences are added.
                                screen.addPreference(category)
                                entries.forEach { entry ->
                                        screen.removePreference(entry)
                                        entry.layoutResource = R.layout.preference_moonlight_root
                                        category.addPreference(entry)
                                }
                        }
                }
        }

        override fun onResume() {
                super.onResume()
                findPreference<Preference>("announcements")?.summary = announcementRepository.unreadCount
                        .takeIf { it > 0 }
                        ?.let { getString(R.string.announcements_unread_summary, it) }
                        ?: getString(R.string.announcements_settings_summary)
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                super.onViewCreated(view, savedInstanceState)
                findPreference<Preference>(AppSettings.KEY_REMOTE_SOURCES)?.let { pref ->
                        val total = viewModel.totalSourcesCount
                        viewModel.enabledSourcesCount.observe(viewLifecycleOwner) {
                                pref.summary = if (it >= 0) {
                                        getString(R.string.enabled_d_of_d, it, total)
                                } else {
                                        resources.getQuantityStringSafe(R.plurals.items, total, total)
                                }
                        }
                }
                addMenuProvider(SettingsSearchMenuProvider(activityViewModel))
        }

        override fun setTitle(title: CharSequence?) {
                if (!resources.getBoolean(R.bool.is_tablet)) {
                        super.setTitle(title)
                }
        }

        private fun bindPreferenceSummary(key: String, @StringRes vararg items: Int) {
                findPreference<Preference>(key)?.summary = items.joinToString { getString(it) }
        }
}
