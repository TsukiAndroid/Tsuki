package io.github.space4414.tsuki.settings.search

import android.annotation.SuppressLint
import android.content.Context
import androidx.annotation.XmlRes
import androidx.fragment.app.FragmentFactory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceScreen
import androidx.preference.get
import dagger.Reusable
import io.github.landwarderer.futon.R
import io.github.space4414.tsuki.backups.ui.periodical.PeriodicalBackupSettingsFragment
import io.github.space4414.tsuki.core.LocalizedAppContext
import io.github.space4414.tsuki.settings.AppearanceSettingsFragment
import io.github.space4414.tsuki.settings.AppearanceNavigationSettingsFragment
import io.github.space4414.tsuki.settings.AppearanceTabBackgroundSettingsFragment
import io.github.space4414.tsuki.settings.DownloadsSettingsFragment
import io.github.space4414.tsuki.settings.ProxySettingsFragment
import io.github.space4414.tsuki.settings.ReaderSettingsFragment
import io.github.space4414.tsuki.settings.ServicesSettingsFragment
import io.github.space4414.tsuki.settings.StorageAndNetworkSettingsFragment
import io.github.space4414.tsuki.settings.SuggestionsSettingsFragment
import io.github.space4414.tsuki.settings.about.AboutSettingsFragment
import io.github.space4414.tsuki.settings.discord.DiscordSettingsFragment
import io.github.space4414.tsuki.settings.sources.SourcesSettingsFragment
import io.github.space4414.tsuki.settings.tracker.TrackerSettingsFragment
import io.github.space4414.tsuki.settings.userdata.BackupsSettingsFragment
import io.github.space4414.tsuki.settings.userdata.storage.DataCleanupSettingsFragment
import javax.inject.Inject

@Reusable
@SuppressLint("RestrictedApi")
class SettingsSearchHelper @Inject constructor(
    @LocalizedAppContext private val context: Context,
) {

    fun inflatePreferences(): List<SettingsItem> {
        val preferenceManager = PreferenceManager(context)
        val result = ArrayList<SettingsItem>()
        preferenceManager.inflateTo(result, R.xml.pref_appearance, emptyList(), AppearanceSettingsFragment::class.java)
        preferenceManager.inflateTo(
            result,
            R.xml.pref_appearance_navigation,
            listOf(context.getString(R.string.appearance), context.getString(R.string.appearance_navigation_search)),
            AppearanceNavigationSettingsFragment::class.java,
        )
        preferenceManager.inflateTo(
            result,
            R.xml.pref_appearance_tab_backgrounds,
            listOf(context.getString(R.string.appearance), context.getString(R.string.tab_backgrounds)),
            AppearanceTabBackgroundSettingsFragment::class.java,
        )
        preferenceManager.inflateTo(result, R.xml.pref_sources, emptyList(), SourcesSettingsFragment::class.java)
        preferenceManager.inflateTo(result, R.xml.pref_reader, emptyList(), ReaderSettingsFragment::class.java)
        preferenceManager.inflateTo(
            result,
            R.xml.pref_network_storage,
            emptyList(),
            StorageAndNetworkSettingsFragment::class.java,
        )
        preferenceManager.inflateTo(result, R.xml.pref_backups, emptyList(), BackupsSettingsFragment::class.java)
        preferenceManager.inflateTo(
            result,
            R.xml.pref_data_cleanup,
            listOf(context.getString(R.string.storage_and_network)),
            DataCleanupSettingsFragment::class.java,
        )
        preferenceManager.inflateTo(result, R.xml.pref_downloads, emptyList(), DownloadsSettingsFragment::class.java)
        preferenceManager.inflateTo(result, R.xml.pref_tracker, emptyList(), TrackerSettingsFragment::class.java)
        preferenceManager.inflateTo(result, R.xml.pref_services, emptyList(), ServicesSettingsFragment::class.java)
        preferenceManager.inflateTo(result, R.xml.pref_about, emptyList(), AboutSettingsFragment::class.java)
        preferenceManager.inflateTo(
            result,
            R.xml.pref_backup_periodic,
            listOf(context.getString(R.string.backup_restore)),
            PeriodicalBackupSettingsFragment::class.java,
        )
        preferenceManager.inflateTo(
            result,
            R.xml.pref_proxy,
            listOf(context.getString(R.string.storage_and_network)),
            ProxySettingsFragment::class.java,
        )
        preferenceManager.inflateTo(
            result,
            R.xml.pref_suggestions,
            listOf(context.getString(R.string.services)),
            SuggestionsSettingsFragment::class.java,
        )
        preferenceManager.inflateTo(
            result,
            R.xml.pref_discord,
            listOf(context.getString(R.string.services)),
            DiscordSettingsFragment::class.java,
        )
        return result
    }

    private fun PreferenceManager.inflateTo(
        result: MutableList<SettingsItem>,
        @XmlRes resId: Int,
        breadcrumbs: List<String>,
        fragmentClass: Class<out PreferenceFragmentCompat>
    ) {
        val screen = inflateFromResource(context, resId, null)
        val screenTitle = screen.title?.toString()
        screen.inflateTo(
            result = result,
            breadcrumbs = if (screenTitle.isNullOrEmpty()) breadcrumbs else breadcrumbs + screenTitle,
            fragmentClass = fragmentClass,
        )
    }

    private fun PreferenceScreen.inflateTo(
        result: MutableList<SettingsItem>,
        breadcrumbs: List<String>,
        fragmentClass: Class<out PreferenceFragmentCompat>
    ): Unit = repeat(preferenceCount) { i ->
        val pref = this[i]
        if (pref is PreferenceScreen) {
            val screenTitle = pref.title?.toString()
            // Some nested settings destinations are regular Fragments rather than
            // PreferenceFragmentCompat (for example the navigation editor). Search
            // indexing must not crash while resolving those entries; keep the owning
            // preference fragment as the destination in that case.
            val childFragmentClass = pref.fragment?.let { fragmentName ->
                runCatching {
                    FragmentFactory.loadFragmentClass(context.classLoader, fragmentName)
                }.getOrNull()
                    ?.takeIf { PreferenceFragmentCompat::class.java.isAssignableFrom(it) }
                    ?.asSubclass(PreferenceFragmentCompat::class.java)
            } ?: fragmentClass
            pref.inflateTo(
                result = result,
                breadcrumbs = if (screenTitle.isNullOrEmpty()) breadcrumbs else breadcrumbs + screenTitle,
                fragmentClass = childFragmentClass,
            )
        } else {
            result.add(
                SettingsItem(
                    key = pref.key ?: return@repeat,
                    title = pref.title ?: return@repeat,
                    breadcrumbs = breadcrumbs,
                    fragmentClass = fragmentClass,
                ),
            )
        }
    }
}
