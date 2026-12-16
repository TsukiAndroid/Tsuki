package io.github.landwarderer.futon.moonlight.ui

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.util.TypedValue
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.graphics.ColorUtils
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import android.text.format.DateUtils
import android.widget.ScrollView
import androidx.core.view.updateLayoutParams
import android.content.Intent
import com.google.android.material.snackbar.Snackbar
import io.github.landwarderer.futon.achievements.domain.Achievement
import io.github.landwarderer.futon.achievements.ui.ProfileActivity
import io.github.landwarderer.futon.core.nav.AppRouter
import io.github.landwarderer.futon.core.ui.widgets.DotsIndicator
import io.github.landwarderer.futon.tracker.domain.model.MangaTracking
import android.app.ActivityManager
import androidx.core.content.getSystemService
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import io.github.landwarderer.futon.core.util.ext.isAnimationsEnabled
import io.github.landwarderer.futon.core.util.ext.isPowerSaveMode
import io.github.landwarderer.futon.history.domain.model.MangaWithHistory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.nav.router
import io.github.landwarderer.futon.main.ui.MainActivity
import io.github.landwarderer.futon.main.ui.MainViewModel
import io.github.landwarderer.futon.image.ui.CoverImageView
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.koitharu.kotatsu.parsers.model.Manga
import io.github.landwarderer.futon.core.prefs.AppSettings
import javax.inject.Inject

/**
 * First Moonlight dashboard slice. It reuses the main ViewModel and existing
 * destinations instead of duplicating history or reader business logic.
 */
@AndroidEntryPoint
class MoonlightHomeFragment : Fragment(R.layout.fragment_moonlight_home) {

        private val mainViewModel by activityViewModels<MainViewModel>()

        @Inject
        lateinit var settings: AppSettings

        private val homeViewModel by viewModels<MoonlightHomeViewModel>()

        private var bannerPager: ViewPager2? = null
        private var bannerAdapter: ContinueBannerAdapter? = null
        private var bannerRecycler: RecyclerView? = null
        private var bannerPageCallback: ViewPager2.OnPageChangeCallback? = null
        private var selectedBannerPage = 0
        private var hasBannerItems = false

        private val topBar = HomeTopBarController(this)
        private var bannerDots: DotsIndicator? = null
        private var updatesAdapter: ShelfAdapter? = null
        private var suggestionsAdapter: ShelfAdapter? = null
        private var libraryAdapter: ShelfAdapter? = null

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                super.onViewCreated(view, savedInstanceState)

                setupContinueBanner(view)
                viewLifecycleOwner.lifecycleScope.launch {
                        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                                while (true) {
                                        delay(settings.homeBannerRotationIntervalSeconds * 1_000L)
                                        if (isHidden) continue
                                        val pager = bannerPager ?: continue
                                        val count = bannerAdapter?.itemCount ?: 0
                                        if (count > 1 && pager.scrollState == ViewPager2.SCROLL_STATE_IDLE) {
                                                pager.setCurrentItem((pager.currentItem + 1) % count, true)
                                        }
                                }
                        }
                }
                viewLifecycleOwner.lifecycleScope.launch {
                        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                                homeViewModel.continueItems.collect(::renderContinueBanner)
                        }
                }


                viewLifecycleOwner.lifecycleScope.launch {
                        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                                mainViewModel.recentManga.collect(::renderRecentManga)
                        }
                }

                setupShelves(view)
                setupChips(view)
                view.findViewById<ScrollView>(R.id.home_scroll).setOnScrollChangeListener { _, _, scrollY, _, _ ->
                        topBar.onScroll(scrollY)
                }
                viewLifecycleOwner.lifecycleScope.launch {
                        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                                launch { homeViewModel.updatedManga.collect(::renderUpdates) }
                                launch { homeViewModel.suggestions.collect(::renderSuggestions) }
                                launch { homeViewModel.library.collect(::renderLibrary) }
                                launch { homeViewModel.pendingAchievements.collect(::showAchievements) }
                        }
                }

                applyDashboardSections()

                view.findViewById<View>(R.id.card_explore).setOnClickListener {
                        (activity as? MainActivity)?.selectMoonlightDestination(R.id.nav_explore)
                }
                view.findViewById<View>(R.id.card_favourites).setOnClickListener {
                        (activity as? MainActivity)?.selectMoonlightDestination(R.id.nav_favorites)
                }
                view.findViewById<View>(R.id.card_history).setOnClickListener {
                        (activity as? MainActivity)?.selectMoonlightDestination(R.id.nav_history)
                }
                view.findViewById<View>(R.id.card_bookmarks).setOnClickListener {
                        router.openBookmarks()
                }
                view.findViewById<View>(R.id.card_downloads).setOnClickListener {
                        router.openDownloads()
                }
        }
 
        private fun renderRecentManga(manga: List<Manga>) {
                val root = view ?: return
                val title = root.findViewById<TextView>(R.id.textView_recent_manga_title)
                val shelf = root.findViewById<View>(R.id.scroll_recent_manga)
                val container = root.findViewById<LinearLayout>(R.id.recent_manga_container)
                val showRecent = manga.isNotEmpty() && "recent_manga" in settings.homeDashboardSections
                title.isVisible = showRecent
                shelf.isVisible = showRecent
                container.removeAllViews()
                manga.forEach { item ->
                        // Reuse the exact default Tsuki manga grid card on Home.
                        val card = layoutInflater.inflate(R.layout.item_manga_grid, container, false)
                        val cover = card.findViewById<CoverImageView>(R.id.imageView_cover)
                        cover.layoutParams = cover.layoutParams.apply {
                                height = dp(if (settings.homeRecentMangaCompact) 148 else 172)
                        }
                        cover.setImageAsync(item.coverUrl, item)
                        card.findViewById<TextView>(R.id.textView_title).text = item.title
                        card.findViewById<View>(R.id.badge).isVisible = false
                        card.findViewById<View>(R.id.iconsView).isVisible = false
                        card.findViewById<View>(R.id.progressView).isVisible = false
                        card.contentDescription = item.title
                        card.setOnClickListener { router.openDetails(item) }
                        container.addView(
                                card,
                                LinearLayout.LayoutParams(
                                        dp(if (settings.homeRecentMangaCompact) 104 else 118),
                                        ViewGroup.LayoutParams.WRAP_CONTENT,
                                ).apply { marginEnd = dp(8) },
                        )
                }
                applyRecentMangaCardSize(container)
                applyDashboardSections()
        }

        private fun applyRecentMangaCardSize(recentContainer: LinearLayout) {
                val cardWidth = dp(if (settings.homeRecentMangaCompact) 104 else 118)
                for (index in 0 until recentContainer.childCount) {
                        val card = recentContainer.getChildAt(index)
                        val params = card.layoutParams as? LinearLayout.LayoutParams ?: continue
                        if (params.width != cardWidth) {
                                params.width = cardWidth
                                card.layoutParams = params
                        }
                }
        }

        override fun onResume() {
                super.onResume()
                topBar.attach()
                view?.findViewById<ScrollView>(R.id.home_scroll)?.let { topBar.onScroll(it.scrollY) }
                applyDashboardSections()
                bannerAdapter?.notifyDataSetChanged()
                updateBannerAnimations()
                homeViewModel.checkAchievements()
        }

        override fun onPause() {
                updateBannerAnimations(active = false)
                topBar.detach()
                super.onPause()
        }

        override fun onHiddenChanged(hidden: Boolean) {
                super.onHiddenChanged(hidden)
                if (hidden) {
                        topBar.detach()
                } else if (isResumed) {
                        topBar.attach()
                        applyDashboardSections()
                }
                updateBannerAnimations(active = !hidden && isResumed)
        }

        override fun onDestroyView() {
                topBar.detach()
                bannerDots = null
                updatesAdapter = null
                suggestionsAdapter = null
                libraryAdapter = null
                bannerPageCallback?.let { bannerPager?.unregisterOnPageChangeCallback(it) }
                bannerPager?.adapter = null
                bannerPager = null
                bannerAdapter = null
                bannerRecycler = null
                bannerPageCallback = null
                super.onDestroyView()
        }

        private fun setupContinueBanner(root: View) {
                val pager = root.findViewById<ViewPager2>(R.id.pager_continue_banner)
                val adapter = ContinueBannerAdapter(
                        onResume = { manga -> router.openReader(manga) },
                        onDetails = { manga -> router.openDetails(manga) },
                        animationDurationMs = settings.homeBannerAnimationSpeedSeconds * 1_000L,
                )
                pager.adapter = adapter
                pager.offscreenPageLimit = 1
                pager.setPageTransformer(createBannerPageTransformer(R.id.banner_container, 0))
                bannerDots = root.findViewById<DotsIndicator>(R.id.banner_dots)?.also { it.bindToViewPager(pager) }
                val recycler = pager.getChildAt(0) as? RecyclerView
                recycler?.overScrollMode = View.OVER_SCROLL_NEVER
                val callback = object : ViewPager2.OnPageChangeCallback() {
                        override fun onPageSelected(position: Int) {
                                selectedBannerPage = position
                                updateBannerAnimations()
                        }
                }
                pager.registerOnPageChangeCallback(callback)
                bannerPager = pager
                bannerAdapter = adapter
                bannerRecycler = recycler
                bannerPageCallback = callback
        }

        private fun renderContinueBanner(items: List<MangaWithHistory>) {
                hasBannerItems = items.isNotEmpty()
                bannerAdapter?.submit(items)
                bannerDots?.isVisible = items.size > 1
                renderMoonCompanion(items)
                applyDashboardSections()
                view?.post { updateBannerAnimations() }
        }

        /**
         * A tiny, optional companion whose mood is derived only from the local
         * reading history already observed by the Home dashboard.
         */
        private fun renderMoonCompanion(items: List<MangaWithHistory>) {
                if (!settings.homeMoonCompanionEnabled) return
                val root = view ?: return
                val lastReadAt = items.firstOrNull()?.history?.updatedAt?.toEpochMilli()
                val elapsed = lastReadAt?.let { (System.currentTimeMillis() - it).coerceAtLeast(0L) }
                val mood = when {
                        elapsed == null -> Triple(
                                "🌙",
                                R.string.home_moon_companion_waiting_title,
                                R.string.home_moon_companion_waiting_message,
                        )
                        elapsed < 60L * 60L * 1_000L -> Triple(
                                "🌕",
                                R.string.home_moon_companion_glowing_title,
                                R.string.home_moon_companion_glowing_message,
                        )
                        elapsed < 24L * 60L * 60L * 1_000L -> Triple(
                                "🌗",
                                R.string.home_moon_companion_cozy_title,
                                R.string.home_moon_companion_cozy_message,
                        )
                        else -> Triple(
                                "😴",
                                R.string.home_moon_companion_sleepy_title,
                                R.string.home_moon_companion_sleepy_message,
                        )
                }
                val title = getString(mood.second)
                val message = getString(mood.third)
                root.findViewById<TextView>(R.id.home_moon_companion_icon).text = mood.first
                root.findViewById<TextView>(R.id.home_moon_companion_title).text = title
                root.findViewById<TextView>(R.id.home_moon_companion_message).text = message
                root.findViewById<View>(R.id.home_moon_companion).contentDescription = "$title. $message"
        }

        private fun updateBannerAnimations(active: Boolean = isResumed) {
                val adapter = bannerAdapter ?: return
                val recycler = bannerRecycler ?: return
                adapter.animationDurationMs = settings.homeBannerAnimationSpeedSeconds * 1_000L
                adapter.applyAnimations(recycler, selectedBannerPage, active && bannerAnimationsAllowed())
        }

        private fun bannerAnimationsAllowed(): Boolean {
                val ctx = context ?: return false
                return settings.homeBannerAnimations &&
                        ctx.isAnimationsEnabled &&
                        !ctx.isPowerSaveMode() &&
                        ctx.getSystemService<ActivityManager>()?.isLowRamDevice != true
        }

        private fun applyDashboardSections() {
                val root = view ?: return
                val sections = settings.homeDashboardSections
                root.findViewById<View>(R.id.home_welcome_header).isVisible = settings.homeWelcomeHeaderVisible
                root.findViewById<View>(R.id.home_moon_companion).isVisible = settings.homeMoonCompanionEnabled
                applyDashboardOrder(root)
                val showContinueReading = hasBannerItems && "continue_reading" in sections
                root.findViewById<View>(R.id.section_continue_reading).isVisible = showContinueReading
                // Without a banner nothing sits behind the top bar, so leave room for it.
                root.findViewById<View>(R.id.home_top_spacer).apply {
                        updateLayoutParams { height = if (showContinueReading) 0 else topBar.appBarHeight }
                        isVisible = !showContinueReading
                }
                val showRecentReading = "recent_manga" in sections &&
                        root.findViewById<LinearLayout>(R.id.recent_manga_container).childCount > 0
                root.findViewById<View>(R.id.section_recent_manga).isVisible = showRecentReading
                root.findViewById<View>(R.id.textView_recent_manga_title).isVisible = showRecentReading
                root.findViewById<View>(R.id.scroll_recent_manga).isVisible = showRecentReading

                val recentContainer = root.findViewById<LinearLayout>(R.id.recent_manga_container)
                applyRecentMangaCardSize(recentContainer)

                val quickAccessGrid = root.findViewById<android.widget.GridLayout>(R.id.grid_quick_access)
                quickAccessGrid.columnCount = if (settings.homeQuickAccessCompact) 1 else 2

                val quickItems = listOf(
                        R.id.card_explore to "explore",
                        R.id.card_favourites to "library",
                        R.id.card_history to "history",
                        R.id.card_bookmarks to "bookmarks",
                        R.id.card_downloads to "downloads",
                )
                val quickAccessDescriptions = mapOf(
                        "explore" to (R.string.home_explore_title to R.string.home_explore_summary),
                        "library" to (R.string.home_favourites_title to R.string.home_favourites_summary),
                        "history" to (R.string.home_history_title to R.string.home_history_summary),
                        "bookmarks" to (R.string.home_bookmarks_title to R.string.home_bookmarks_summary),
                        "downloads" to (R.string.home_downloads_title to R.string.home_downloads_summary),
                )
                quickItems.forEach { (id, key) ->
                        val card = root.findViewById<View>(id)
                        card.isVisible = key in sections
                        quickAccessDescriptions[key]?.let { (title, summary) ->
                                card.contentDescription = getString(title) + ". " + getString(summary)
                        }
                }
                applyQuickAccessOrder(root, quickItems)
                val hasQuickAccessItems = quickItems.any { it.second in sections }
                root.findViewById<View>(R.id.section_quick_access).isVisible = hasQuickAccessItems
                root.findViewById<View>(R.id.textView_quick_access_title).isVisible = hasQuickAccessItems
        }

        private fun applyQuickAccessOrder(
                root: View,
                quickItems: List<Pair<Int, String>>,
        ) {
                val grid = root.findViewById<android.widget.GridLayout>(R.id.grid_quick_access)
                val viewsByKey = quickItems.associate { (id, key) -> key to root.findViewById<View>(id) }
                val orderedViews = settings.homeQuickAccessOrder.mapNotNull(viewsByKey::get)
                orderedViews.forEach { child ->
                        val currentIndex = grid.indexOfChild(child)
                        if (currentIndex >= 0) {
                                grid.removeViewAt(currentIndex)
                                grid.addView(child)
                        }
                }
        }

        private fun applyDashboardOrder(root: View) {
                val container = root.findViewById<LinearLayout>(R.id.home_body) ?: return
                val sectionViews = mapOf(
                        "recent_manga" to root.findViewById<View>(R.id.section_recent_manga),
                        "quick_access" to root.findViewById<View>(R.id.section_quick_access),
                )
                // Keep the welcome header in place, then append dashboard sections in
                // their saved order. Inserting at index + 2 is unsafe here: after the
                // sections are detached the container may contain only the header.
                sectionViews.values.forEach(container::removeView)
                val savedOrder = settings.homeDashboardOrder
                        .filter { it in sectionViews }
                        .distinct()
                val orderedKeys = savedOrder + sectionViews.keys.filterNot { it in savedOrder }
                orderedKeys.forEach { key ->
                        sectionViews[key]?.let(container::addView)
                }
        }

        private fun setupShelves(root: View) {
                updatesAdapter = ShelfAdapter(onClick = { router.openDetails(it) }).also {
                        root.findViewById<RecyclerView>(R.id.rv_updates).adapter = it
                }
                suggestionsAdapter = ShelfAdapter(onClick = { router.openDetails(it) }).also {
                        root.findViewById<RecyclerView>(R.id.rv_suggestions).adapter = it
                }
                libraryAdapter = ShelfAdapter(onClick = { router.openDetails(it) }).also {
                        root.findViewById<RecyclerView>(R.id.rv_library).adapter = it
                }
                root.findViewById<View>(R.id.btn_updates_all).setOnClickListener {
                        startActivity(AppRouter.mangaUpdatesIntent(requireContext()))
                }
                root.findViewById<View>(R.id.btn_suggestions_all).setOnClickListener {
                        router.openSuggestions()
                }
                root.findViewById<View>(R.id.btn_library_all).setOnClickListener {
                        (activity as? MainActivity)?.selectMoonlightDestination(R.id.nav_favorites)
                }
        }

        private fun showAchievements(items: List<Achievement>) {
                if (items.isEmpty()) return
                val root = view ?: return
                val text = if (items.size == 1) {
                        getString(R.string.profile_unlocked_one, getString(items.first().titleRes))
                } else {
                        getString(R.string.profile_unlocked_many, items.size)
                }
                homeViewModel.consumeAchievements()
                Snackbar.make(root, text, Snackbar.LENGTH_LONG)
                        .setAction(R.string.profile_view) {
                                startActivity(Intent(requireContext(), ProfileActivity::class.java))
                        }
                        .show()
        }

        private fun setupChips(root: View) {
                root.findViewById<View>(R.id.chip_profile).setOnClickListener {
                        startActivity(Intent(requireContext(), ProfileActivity::class.java))
                }
                root.findViewById<View>(R.id.chip_updates).setOnClickListener {
                        startActivity(AppRouter.mangaUpdatesIntent(requireContext()))
                }
                root.findViewById<View>(R.id.chip_bookmarks).setOnClickListener { router.openBookmarks() }
                root.findViewById<View>(R.id.chip_downloads).setOnClickListener { router.openDownloads() }
                root.findViewById<View>(R.id.chip_history).setOnClickListener {
                        (activity as? MainActivity)?.selectMoonlightDestination(R.id.nav_history)
                }
        }

        private fun renderUpdates(items: List<MangaTracking>) {
                val now = System.currentTimeMillis()
                val shelf = items.distinctBy { it.manga.id }.map { tracking ->
                        ShelfItem(
                                manga = tracking.manga,
                                badge = tracking.newChapters.takeIf { it > 0 }
                                        ?.let { getString(R.string.home_shelf_new_badge, it) },
                                subtitle = tracking.lastChapterDate?.let { date ->
                                        DateUtils.getRelativeTimeSpanString(
                                                date.toEpochMilli(),
                                                now,
                                                DateUtils.MINUTE_IN_MILLIS,
                                                DateUtils.FORMAT_ABBREV_RELATIVE,
                                        ).toString()
                                },
                        )
                }
                showShelf(R.id.section_updates, updatesAdapter, shelf)
        }

        private fun renderSuggestions(items: List<Manga>) {
                showShelf(R.id.section_suggestions, suggestionsAdapter, items.distinctBy { it.id }.map { ShelfItem(it) })
        }

        private fun renderLibrary(items: List<Manga>) {
                showShelf(R.id.section_library, libraryAdapter, items.distinctBy { it.id }.map { ShelfItem(it) })
        }

        private fun showShelf(sectionId: Int, adapter: ShelfAdapter?, items: List<ShelfItem>) {
                adapter?.submit(items)
                view?.findViewById<View>(sectionId)?.isVisible = items.isNotEmpty()
        }


        private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
