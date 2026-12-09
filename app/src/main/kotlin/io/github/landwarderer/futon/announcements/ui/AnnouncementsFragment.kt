package io.github.landwarderer.futon.announcements.ui

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.card.MaterialCardView
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.announcements.data.Announcement
import io.github.landwarderer.futon.announcements.data.AnnouncementRepository
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.settings.SettingsActivity
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AnnouncementsFragment : Fragment() {

    @Inject lateinit var repository: AnnouncementRepository
    private lateinit var content: LinearLayout
    private lateinit var refreshLayout: SwipeRefreshLayout
    private lateinit var scrollView: ScrollView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        content = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16 * resources.displayMetrics.density).toInt())
        }
        scrollView = ScrollView(requireContext()).apply {
            isFillViewport = true
            addView(content)
        }
        refreshLayout = SwipeRefreshLayout(requireContext()).apply {
            addView(scrollView)
            setOnRefreshListener { refresh(force = true) }
        }
        return refreshLayout
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        viewLifecycleOwner.lifecycleScope.launch {
            repository.announcements.collect { render(it) }
        }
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
            repository.refresh(force)
            if (isResumed) repository.markAllRead()
            refreshLayout.isRefreshing = false
            render(repository.announcements.value)
        }
    }

    private fun render(items: List<Announcement>) {
        if (!isAdded || !::content.isInitialized) return
        content.removeAllViews()
        if (items.isEmpty()) {
            content.addView(TextView(requireContext()).apply {
                text = "You're all caught up. New Tsuki announcements will appear here."
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(24)
            }, LinearLayout.LayoutParams(-1, -1))
            return
        }
        items.forEach { item ->
            content.addView(createCard(item), LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = (12 * resources.displayMetrics.density).toInt()
            })
        }
    }

    private fun createCard(item: Announcement): View {
        val card = MaterialCardView(requireContext()).apply {
            radius = 20f * resources.displayMetrics.density
            cardElevation = 0f
            strokeWidth = (1 * resources.displayMetrics.density).toInt()
            val inset = (18 * resources.displayMetrics.density).toInt()
            setContentPadding(inset, inset, inset, inset)
        }
        val column = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        column.addView(TextView(requireContext()).apply {
            text = item.category.replaceFirstChar { it.uppercase() }
            textSize = 12f
            setTypeface(typeface, Typeface.BOLD)
            alpha = 0.72f
        })
        column.addView(TextView(requireContext()).apply {
            text = item.title
            textSize = 19f
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 8, 0, 6)
        })
        column.addView(TextView(requireContext()).apply {
            text = item.body
            textSize = 15f
            setLineSpacing(2f, 1.08f)
        })
        if (item.publishedAt.isNotBlank()) {
            column.addView(TextView(requireContext()).apply {
                text = item.publishedAt.take(10)
                textSize = 12f
                alpha = 0.65f
                setPadding(0, 12, 0, 0)
            })
        }
        card.addView(column)
        item.url?.let { link ->
            val uri = runCatching { Uri.parse(link) }.getOrNull()
            if (uri?.scheme == "https") {
                card.isClickable = true
                card.setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
            }
        }
        return card
    }
}
