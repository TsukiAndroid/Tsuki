package io.github.space4414.tsuki.announcements.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import dagger.hilt.android.AndroidEntryPoint
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.announcements.data.AnnouncementRepository
import io.github.space4414.tsuki.compose.theme.TsukiComposeTheme
import io.github.space4414.tsuki.settings.SettingsActivity
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AnnouncementsFragment : Fragment() {

    @Inject lateinit var repository: AnnouncementRepository
    private lateinit var refreshLayout: SwipeRefreshLayout

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        val composeView = ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        }
        refreshLayout = SwipeRefreshLayout(requireContext()).apply {
            addView(composeView)
            setOnRefreshListener { refresh(force = true) }
        }
        composeView.setContent {
            val announcements by repository.announcements.collectAsState()
            TsukiComposeTheme {
                AnnouncementsScreen(
                    announcements = announcements,
                    refreshIntervalMinutes = repository.refreshIntervalMinutes,
                    onRefreshIntervalChanged = { repository.refreshIntervalMinutes = it },
                    onOpenLink = ::openAnnouncementLink,
                )
            }
        }
        return refreshLayout
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        refresh()
    }

    override fun onResume() {
        super.onResume()
        repository.markAllRead()
        (activity as? SettingsActivity)?.setSectionTitle(getString(R.string.announcements))
    }

    private fun refresh(force: Boolean = false) {
        viewLifecycleOwner.lifecycleScope.launch {
            refreshLayout.isRefreshing = true
            try {
                repository.refresh(force)
                if (isResumed) repository.markAllRead()
            } finally {
                refreshLayout.isRefreshing = false
            }
        }
    }

    private fun openAnnouncementLink(link: String) {
        val uri = runCatching { Uri.parse(link) }.getOrNull() ?: return
        if (uri.scheme != "https") return
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
}
