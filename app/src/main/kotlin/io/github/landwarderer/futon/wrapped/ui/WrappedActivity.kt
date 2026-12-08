package io.github.landwarderer.futon.moonlog.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Intent
import android.content.ClipData
import android.net.Uri
import android.os.SystemClock
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.View
import android.view.ViewGroup
import android.graphics.drawable.GradientDrawable
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.target.ImageViewTarget
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.db.MangaDatabase
import io.github.landwarderer.futon.moonlog.data.ReadingEventEntity
import io.github.landwarderer.futon.moonlog.data.ReadingSessionEntity
import io.github.landwarderer.futon.moonlog.data.LegacyProgressEntity
import io.github.landwarderer.futon.moonlog.data.MoonlogAnalytics
import io.github.landwarderer.futon.moonlog.data.MoonlogPersonality
import io.github.landwarderer.futon.moonlog.data.MoonlogPersonalityPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.abs

@AndroidEntryPoint
class MoonlogActivity : AppCompatActivity() {

    @Inject lateinit var database: MangaDatabase
    @Inject lateinit var imageLoader: ImageLoader

    private var selectedYear = max(MIN_MOONLOG_YEAR, Calendar.getInstance().get(Calendar.YEAR))
    private lateinit var content: LinearLayout
    private lateinit var yearLabel: TextView
    private lateinit var nextYearButton: MaterialButton
    private lateinit var previousYearButton: MaterialButton
    private var currentSummary: Summary? = null
    private lateinit var dashboardRoot: View
    private var storyPager: ViewPager2? = null
    private var showingStory = false
    private var backButton: MaterialButton? = null
    private var nextButton: MaterialButton? = null
    private var moonLabel: TextView? = null
    private var storyProgressFills: List<View> = emptyList()
    private var storyProgressAnimator: ValueAnimator? = null
    private var storyProgressGeneration = 0
    private var storyDownX = 0f
    private var storyDownY = 0f
    private var storyTapCandidate = false
    private var storyTouchStartedAt = 0L
    private var storyTouchOnPager = false
    private var storyProgressPaused = false
    private var storyCountViews: List<TextView> = emptyList()
    private var storyTopMangaRows: List<View> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(resolveColor(com.google.android.material.R.attr.colorSurface))
        }
        val toolbar = MaterialToolbar(this).apply {
            title = getString(R.string.moonlog_title)
            setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
            setNavigationOnClickListener { finish() }
        }
        root.addView(toolbar, LinearLayout.LayoutParams(-1, dp(56)))
        val yearRow = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        val previous = MaterialButton(this).apply {
            text = "‹"
            cornerRadius = dp(14)
            setOnClickListener { if (selectedYear > MIN_MOONLOG_YEAR) { selectedYear--; loadYear() } }
        }
        previousYearButton = previous
        yearLabel = TextView(this).apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER }
        val next = MaterialButton(this).apply {
            text = "›"
            cornerRadius = dp(14)
            setOnClickListener { if (selectedYear < Calendar.getInstance().get(Calendar.YEAR)) { selectedYear++; loadYear() } }
        }
        nextYearButton = next
        yearRow.addView(previous, LinearLayout.LayoutParams(dp(56), dp(48)))
        yearRow.addView(yearLabel, LinearLayout.LayoutParams(0, dp(48), 1f))
        yearRow.addView(next, LinearLayout.LayoutParams(dp(56), dp(48)))
        root.addView(yearRow)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(24))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        dashboardRoot = root
        setContentView(root)
        loadYear()
    }

    private fun loadYear() {
        yearLabel.text = selectedYear.toString()
        previousYearButton.isEnabled = selectedYear > MIN_MOONLOG_YEAR
        nextYearButton.isEnabled = selectedYear < Calendar.getInstance().get(Calendar.YEAR)
        content.removeAllViews()
        addText("Gathering your reading year…", 16f)
        lifecycleScope.launch {
            val summary = withContext(Dispatchers.IO) {
                val (start, end) = MoonlogAnalytics.calendarYearBounds(selectedYear)
                val previousStart = if (selectedYear > MIN_MOONLOG_YEAR) MoonlogAnalytics.calendarYearBounds(selectedYear - 1).first else start
                val events = database.getMoonlogDao().getEventsForYear(start, end)
                val sessions = database.getMoonlogDao().getSessionsForYear(start, end)
                val previous = if (selectedYear > MIN_MOONLOG_YEAR) database.getMoonlogDao().getEventsForYear(previousStart, start) else emptyList()
                val previousSessions = if (selectedYear > MIN_MOONLOG_YEAR) database.getMoonlogDao().getSessionsForYear(previousStart, start) else emptyList()
                val legacyProgress = database.getMoonlogDao().getLegacyProgress()
                val mangaEventCounts = events.filter { it.contentType == "MANGA" }.groupingBy { it.mangaId }.eachCount()
                val mangaSessionCounts = sessions.filter { it.contentType == "MANGA" }.groupingBy { it.mangaId }.eachCount()
                val legacyTopIds = legacyProgress.sortedByDescending { it.estimatedChapters }.take(5).map { it.mangaId }
                val topIds = ((mangaEventCounts.keys + mangaSessionCounts.keys).distinct()
                    .sortedWith(compareByDescending<Long> { mangaEventCounts[it] ?: 0 }
                        .thenByDescending { mangaSessionCounts[it] ?: 0 })
                    .take(5) + legacyTopIds).distinct()
                val coverUrls = mutableMapOf<Long, String?>()
                for (mangaId in topIds) coverUrls[mangaId] = database.getMoonlogDao().getCoverUrl(mangaId)
                Summary.build(selectedYear, events, sessions, previous, previousSessions, legacyProgress, coverUrls)
            }
            currentSummary = summary
            render(summary)
        }
    }

    private fun render(s: Summary) {
        content.removeAllViews()
        addText("MOONLOG · YOUR YEAR IN READING", 13f, true)
        addText("${s.year}", 42f, true)
        addText("A year written one chapter at a time.", 16f)
        if (s.chapters == 0) addText("No completed chapters have been recorded for this year yet.", 14f)
        if (s.legacyEstimatedChapters > 0) {
            addText(
                "Before Moonlog: approximately ${number(s.legacyEstimatedChapters)} chapters reached across ${number(s.legacySeriesCount)} series (estimated from saved History progress). This one-time estimate has no reliable date and is not included in yearly totals or the moon calendar.",
                12f,
            )
        }
        val stats = listOf(
            "CHAPTERS" to number(s.chapters),
            "PAGES" to number(s.pages),
            "READING TIME" to formatDuration(s.durationMs),
            "SESSIONS" to number(s.sessions),
        )
        stats.chunked(2).forEach { rowStats ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            rowStats.forEachIndexed { index, (label, value) ->
                val statCard = card().apply {
                    radius = dp(18).toFloat()
                    strokeWidth = dp(1)
                    strokeColor = 0xFF81799F.toInt()
                }
                val column = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                    minimumHeight = dp(84)
                }
                column.addView(textView(value, 21f, true))
                column.addView(textView(label, 12f, false))
                statCard.addView(column, ViewGroup.LayoutParams(-1, -1))
                row.addView(statCard, LinearLayout.LayoutParams(0, -1, 1f).apply {
                    if (index == 0) marginEnd = dp(6) else marginStart = dp(6)
                })
            }
            content.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        }
        addSection("YOUR READING MIX")
        addText("Manga: ${s.mangaCount} chapters   •   Light novels: ${s.novelCount}   •   Unknown: ${s.unknownCount}", 14f)
        addText("You explored ${s.seriesCount} different series across ${s.sourceCount} sources.", 14f)
        addText("Source-marked finished series: ${s.finishedSeriesCount}  •  Source-marked abandoned series: ${s.abandonedSeriesCount}", 13f)
        addSection("YOUR TOP GENRES")
        if (s.topGenres.isEmpty()) addText("Genre details will appear as you complete chapters from sources that provide tags.", 13f)
        s.topGenres.forEachIndexed { index, pair -> addText("${index + 1}. ${pair.first}  ·  ${pair.second} chapters", 14f) }
        addSection("YOUR TOP MANGA")
        if (s.mangaCount > 0 && s.topManga.isNotEmpty()) {
            s.topManga.forEachIndexed { index, manga -> addText("${index + 1}. ${safeTitle(manga.title)}  ·  ${number(manga.chapters)} chapters", 15f) }
        } else if (s.legacyTopManga.isNotEmpty()) {
            addText("Estimated from saved History progress. These totals are not assigned to a calendar year.", 12f)
            s.legacyTopManga.forEachIndexed { index, manga -> addText("${index + 1}. ${safeTitle(manga.title)}  ·  about ${number(manga.chapters)} chapters", 15f) }
        } else {
            addText(if (!s.hasEnoughHistory) "Your Moonlog is just getting started. Finish a few chapters and your favorites will appear here." else "Your sources have not identified any manga entries for this year yet.", 14f)
        }
        addSection("MOST REVISITED SERIES")
        s.topSeries.forEachIndexed { index, pair -> addText("${index + 1}. ${safeTitle(pair.first)}  ·  ${pair.second} sessions", 14f) }
        addSection("WHERE YOU READ")
        s.topSources.forEachIndexed { index, pair -> addText("${index + 1}. ${pair.first}  ·  ${pair.second} sessions", 14f) }
        addSection("YOUR READING RHYTHM")
        addText("Longest streak: ${s.longestStreak} days", 15f)
        addText("Busiest weekday: ${s.busiestDay}", 15f)
        addText("Peak month: ${s.busiestMonth}", 15f)
        addText("Reading personality: ${s.personality.name}", 18f, true)
        addText(s.personality.description, 14f)
        addText(s.personality.stat, 13f)
        if (s.personalityIsEstimated) addText("This personality is an estimate based on saved History progress, not dated Moonlog activity.", 12f)
        addText("Biggest reader session: ${formatDuration(s.biggestBingeMs)}", 14f)
        addText("First completed: ${safeTitle(s.firstSeries)}", 14f)
        addText("Last completed: ${safeTitle(s.lastSeries)}", 14f)
        addSection("MOON CALENDAR")
        addText("Each moon marks a day. Brighter moons mean more completed chapters.", 12f)
        s.months.forEach { (month, days) ->
            addText(month, 13f, true)
            addText(days.joinToString(" "), 14f)
        }
        if (s.year > MIN_MOONLOG_YEAR) {
            addSection("COMPARED WITH ${s.year - 1}")
            val delta = s.chapters - s.previousYearChapters
            addText(if (delta >= 0) "+${number(delta)} completed chapters" else "${number(delta)} completed chapters", 16f, true)
            addText("${signed(s.pages - s.previousYearPages)} pages compared with last year", 14f)
            addText("${signedDuration(s.durationMs - s.previousYearDurationMs)} reading time compared with last year", 14f)
        } else {
            addSection("Tsuki's first year")
            addText("Moonlog begins in 2026. Year-over-year comparisons will appear once another calendar year of reading is available.", 13f)
        }
        if (s.legacyEstimatedChapters > 0) {
            addText("Estimated pre-Moonlog progress: about ${number(s.legacyEstimatedChapters)} chapters across ${number(s.legacySeriesCount)} series. This one-time estimate comes from saved History progress and is not included in yearly totals or the moon calendar. From this Moonlog onward, exact chapter stats will be recorded.", 12f)
        }
        addText("Pages and reading time are attributed to the year a reader session starts. Session duration is clipped at the calendar-year boundary.", 12f)
        if (s.importedSessionCount > 0) {
            addText("Imported ${number(s.importedSessionCount)} previous reading sessions from Tsuki Stats. Older chapter-completion timestamps were not available to reconstruct.", 12f)
        } else {
            addText("Chapter-level tracking begins when Moonlog is enabled. Earlier Stats sessions are imported when available.", 12f)
        }
        val story = MaterialButton(this).apply {
            text = "Experience your Moonlog  ☾"
            cornerRadius = dp(18)
            setOnClickListener { showStory(s) }
        }
        content.addView(story, LinearLayout.LayoutParams(-1, dp(56)).apply { topMargin = dp(20) })
        val share = MaterialButton(this).apply {
            text = getString(R.string.moonlog_share)
            cornerRadius = dp(16)
            setOnClickListener { shareStoryPages(s) }
        }
        content.addView(share, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(16) })
        val clear = MaterialButton(this).apply {
            text = getString(R.string.moonlog_clear)
            cornerRadius = dp(16)
            setOnClickListener {
                androidx.appcompat.app.AlertDialog.Builder(this@MoonlogActivity)
                    .setTitle(R.string.moonlog_clear)
                    .setMessage(R.string.moonlog_clear_confirm)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.clear) { _, _ ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            database.getMoonlogDao().clearEvents()
                            database.getMoonlogDao().clearSessions()
                            database.getMoonlogDao().clearLegacyProgress()
                            withContext(Dispatchers.Main) { loadYear() }
                        }
                    }.show()
            }
        }
        content.addView(clear, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
    }


    private fun showStory(summary: Summary) {
        showingStory = true
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF090914.toInt())
        }
        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(12), dp(8))
        }
        moonLabel = TextView(this).apply {
            text = "🌑"
            textSize = 25f
            gravity = Gravity.CENTER
        }
        header.addView(moonLabel, LinearLayout.LayoutParams(dp(38), dp(44)))
        val brand = TextView(this).apply {
            text = "MOONLOG"
            textSize = 13f
            letterSpacing = 0.16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFFE9E3FF.toInt())
        }
        header.addView(brand, LinearLayout.LayoutParams(0, dp(44), 1f))
        header.addView(MaterialButton(this).apply {
            text = "Skip"
            cornerRadius = dp(16)
            setOnClickListener { closeStory() }
        }, LinearLayout.LayoutParams(-2, dp(44)))
        root.addView(header)

        val pageCount = 7
        val indicators = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), dp(4), dp(16), dp(12))
        }
        val progressViews = ArrayList<View>(pageCount)
        repeat(pageCount) { index ->
            val track = FrameLayout(this).apply {
                background = GradientDrawable().apply {
                    cornerRadius = dp(4).toFloat()
                    setColor(0xFF514B68.toInt())
                }
            }
            val fill = View(this).apply {
                background = GradientDrawable().apply {
                    cornerRadius = dp(4).toFloat()
                    setColor(0xFFE8D9FF.toInt())
                }
                pivotX = 0f
                scaleX = 0f
            }
            track.addView(fill, FrameLayout.LayoutParams(-1, -1))
            progressViews += fill
            indicators.addView(track, LinearLayout.LayoutParams(0, dp(4), 1f).apply {
                if (index != pageCount - 1) marginEnd = dp(5)
            })
        }
        storyProgressFills = progressViews
        root.addView(indicators)

        val pager = ViewPager2(this).apply {
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            offscreenPageLimit = 1
            clipToPadding = true
            clipChildren = true
            setPageTransformer { page, position ->
                page.alpha = 1f - (abs(position) * 0.16f).coerceAtMost(0.16f)
                page.translationX = 0f
            }
            adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
                    object : RecyclerView.ViewHolder(FrameLayout(parent.context).apply {
                        layoutParams = RecyclerView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }) {}
                override fun getItemCount(): Int = pageCount
                override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                    val frame = holder.itemView as FrameLayout
                    frame.removeAllViews()
                    val page = storyPage(position, summary)
                    page.alpha = 0f
                    page.translationY = dp(12).toFloat()
                    frame.addView(page, FrameLayout.LayoutParams(-1, -1))
                    page.animate().alpha(1f).translationY(0f).setDuration(240L).start()
                }
            }
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    moonLabel?.text = moonPhase(position)
                    backButton?.isEnabled = position > 0
                    nextButton?.text = if (position == pageCount - 1) "Share Moonlog" else "Next  →"
                    startStoryProgress(position)
                    if (position == 1) animateStoryStats(summary)
                    if (position == 2) animateTopMangaRows()
                }
            })
        }
        storyPager = pager
        pager.clipToPadding = true
        pager.clipChildren = true
        (pager.getChildAt(0) as? RecyclerView)?.apply {
            clipToPadding = true
            clipChildren = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        root.clipChildren = true
        root.clipToPadding = true
        root.addView(pager, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(20))
        }
        val back = MaterialButton(this).apply {
            text = "←  Back"
            cornerRadius = dp(18)
            isEnabled = false
            setOnClickListener { if (pager.currentItem > 0) pager.currentItem -= 1 }
        }
        backButton = back
        val next = MaterialButton(this).apply {
            text = "Next  →"
            cornerRadius = dp(18)
            setOnClickListener {
                if (pager.currentItem < pageCount - 1) pager.currentItem += 1
                else shareStoryPages(summary)
            }
        }
        nextButton = next
        footer.addView(back, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginEnd = dp(8) })
        footer.addView(next, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginStart = dp(8) })
        root.addView(footer)
        setContentView(root)
        pager.post { startStoryProgress(pager.currentItem) }
    }

    private fun startStoryProgress(position: Int) {
        val generation = ++storyProgressGeneration
        storyProgressAnimator?.cancel()
        storyProgressFills.forEachIndexed { index, fill -> fill.scaleX = if (index < position || (index == position && position == storyProgressFills.lastIndex)) 1f else 0f }
        if (position >= storyProgressFills.lastIndex) return
        val active = storyProgressFills.getOrNull(position) ?: return
        storyProgressAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 6500L
            addUpdateListener { active.scaleX = it.animatedValue as Float }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (generation == storyProgressGeneration && showingStory && storyPager?.currentItem == position) {
                        storyPager?.setCurrentItem(position + 1, true)
                    }
                }
            })
            start()
        }
    }

    private fun moonPhase(position: Int) = arrayOf("🌑", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗")[position.coerceIn(0, 6)]

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (showingStory) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    storyDownX = event.rawX
                    storyDownY = event.rawY
                    storyTouchStartedAt = SystemClock.uptimeMillis()
                    storyTapCandidate = true
                    val pager = storyPager
                    val location = IntArray(2)
                    pager?.getLocationOnScreen(location)
                    storyTouchOnPager = pager != null &&
                        event.rawY >= location[1] && event.rawY <= location[1] + pager.height
                    if (storyTouchOnPager) {
                        storyProgressAnimator?.pause()
                        storyProgressPaused = true
                        pager?.isUserInputEnabled = false
                    }
                }
                MotionEvent.ACTION_MOVE -> {
                    val slop = ViewConfiguration.get(this).scaledTouchSlop
                    if (abs(event.rawX - storyDownX) > slop || abs(event.rawY - storyDownY) > slop) {
                        storyTapCandidate = false
                        // A real swipe is still allowed. A stationary long-press remains paused.
                        if (storyProgressPaused) {
                            storyProgressAnimator?.resume()
                            storyProgressPaused = false
                        }
                        storyPager?.isUserInputEnabled = true
                    }
                }
                MotionEvent.ACTION_CANCEL -> {
                    storyTapCandidate = false
                    if (storyProgressPaused) storyProgressAnimator?.resume()
                    storyProgressPaused = false
                    storyPager?.isUserInputEnabled = true
                    storyTouchOnPager = false
                }
            }
        }
        val handled = super.dispatchTouchEvent(event)
        if (showingStory && event.actionMasked == MotionEvent.ACTION_UP) {
            val heldForLongPress = SystemClock.uptimeMillis() - storyTouchStartedAt >= ViewConfiguration.getLongPressTimeout()
            storyPager?.isUserInputEnabled = true
            if (storyProgressPaused) storyProgressAnimator?.resume()
            storyProgressPaused = false
            if (storyTouchOnPager && storyTapCandidate && !heldForLongPress) {
                val pager = storyPager
                if (pager != null) {
                    if (event.rawX < resources.displayMetrics.widthPixels / 2f) {
                        if (pager.currentItem > 0) pager.setCurrentItem(pager.currentItem - 1, true)
                    } else if (pager.currentItem < 6) {
                        pager.setCurrentItem(pager.currentItem + 1, true)
                    }
                }
            }
            storyTapCandidate = false
            storyTouchOnPager = false
        }
        return handled
    }

    private fun closeStory() {
        showingStory = false
        storyProgressGeneration++
        storyProgressAnimator?.cancel()
        storyProgressAnimator = null
        storyPager?.isUserInputEnabled = true
        storyProgressFills = emptyList()
        storyPager = null
        storyTouchOnPager = false
        storyProgressPaused = false
        backButton = null
        nextButton = null
        moonLabel = null
        storyCountViews = emptyList()
        storyTopMangaRows = emptyList()
        setContentView(dashboardRoot)
    }

    override fun onBackPressed() {
        if (showingStory) closeStory() else super.onBackPressed()
    }

    private fun storyPage(index: Int, s: Summary): View {
        val palettes = arrayOf(
            intArrayOf(0xFF17112F.toInt(), 0xFF39245F.toInt()),
            intArrayOf(0xFF101B35.toInt(), 0xFF354D78.toInt()),
            intArrayOf(0xFF241331.toInt(), 0xFF633A69.toInt()),
            intArrayOf(0xFF102A32.toInt(), 0xFF28616A.toInt()),
            intArrayOf(0xFF241B3B.toInt(), 0xFF57416F.toInt()),
            intArrayOf(0xFF111B35.toInt(), 0xFF344B70.toInt()),
            intArrayOf(0xFF261A3B.toInt(), 0xFF754A72.toInt()),
        )
        val frame = FrameLayout(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, palettes[index])
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(18), dp(24), dp(24))
        }
        fun line(value: String, size: Float, bold: Boolean = false, color: Int = 0xFFFFFFFF.toInt()): TextView {
            val view = TextView(this).apply {
                text = value
                textSize = size
                gravity = Gravity.CENTER
                setTextColor(color)
                if (bold) typeface = Typeface.DEFAULT_BOLD
                setPadding(0, dp(6), 0, dp(6))
            }
            column.addView(view, LinearLayout.LayoutParams(-1, -2))
            return view
        }
        fun detail(value: String) = line(value, 15f, false, 0xFFDCD6EF.toInt())
        when (index) {
            0 -> {
                line("✦  YOUR YEAR IN READING  ✦", 13f, true, 0xFFE8D9FF.toInt())
                line(s.year.toString(), 68f, true)
                line("A year written one chapter at a time.", 20f)
                detail("A year written one chapter at a time.")
                if (s.legacyEstimatedChapters > 0) {
                    line("ABOUT ${number(s.legacyEstimatedChapters)}", 40f, true)
                    detail("estimated chapters from saved History progress across ${number(s.legacySeriesCount)} series.")
                    detail("This is a one-time estimate, not a dated yearly total. From this Moonlog onward, exact chapter stats will be shown.")
                }
            }
            1 -> {
                line("THE NUMBERS HAVE A STORY", 14f, true, 0xFFE8D9FF.toInt())
                if (!s.hasEnoughHistory) {
                    line("Keep reading,", 32f, true)
                    line("your Moonlog is just getting started.", 22f, true)
                    detail("Your reading stats will bloom here as you complete chapters and build a little reading history.")
                } else {
                    val chapters = line("0", 62f, true)
                    line("CHAPTERS COMPLETED", 20f)
                    val pages = line("0 pages viewed", 16f)
                    val sessions = line("0 reading sessions", 16f)
                    detail("${formatDuration(s.durationMs)} spent reading")
                    if (s.legacyEstimatedChapters > 0) {
                        detail("Before exact tracking: about ${number(s.legacyEstimatedChapters)} chapters estimated from saved History across ${number(s.legacySeriesCount)} series. Not included in the yearly total.")
                    }
                    storyCountViews = listOf(chapters, pages, sessions)
                }
            }
            2 -> {
                line("YOUR TOP MANGA", 14f, true, 0xFFE8D9FF.toInt())
                val usingEstimatedManga = s.mangaCount == 0 && s.legacyTopManga.isNotEmpty()
                val displayedTopManga = if (usingEstimatedManga) s.legacyTopManga else s.topManga
                if (displayedTopManga.isEmpty()) {
                    line("Your Moonlog is just getting started.", 25f, true)
                    detail(if (!s.hasEnoughHistory) "Finish a few chapters and your most-read manga will appear here." else "Your sources have not identified any manga entries for this year yet.")
                } else {
                    if (usingEstimatedManga) detail("Estimated from saved History progress. These are not calendar-year chapter counts.")
                    val staggeredRows = ArrayList<View>()
                    displayedTopManga.forEachIndexed { rowIndex, manga ->
                        val large = rowIndex == 0
                        val row = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            setPadding(dp(7), dp(5), dp(7), dp(5))
                            alpha = if (large) 1f else 0f
                            translationX = if (large) 0f else dp(24).toFloat()
                        }
                        val cover = ImageView(this).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            setBackgroundColor(0x553C3557)
                        }
                        row.addView(cover, LinearLayout.LayoutParams(dp(if (large) 104 else 46), dp(if (large) 142 else 60)))
                        loadCachedCover(cover, manga.coverUrl)
                        val info = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                            gravity = Gravity.CENTER_VERTICAL
                            setPadding(dp(11), 0, 0, 0)
                        }
                        info.addView(TextView(this).apply {
                            text = if (large) "#1 MOST READ" else "#${rowIndex + 1}"
                            textSize = 11f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(0xFFE8D9FF.toInt())
                        })
                        info.addView(TextView(this).apply {
                            text = safeTitle(manga.title)
                            textSize = if (large) 18f else 14f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(0xFFFFFFFF.toInt())
                            maxLines = 2
                        })
                        info.addView(TextView(this).apply {
                            text = if (usingEstimatedManga) "about ${number(manga.chapters)} chapters · estimated" else if (manga.chapters > 0) "${number(manga.chapters)} chapters" else "${number(manga.sessions)} sessions · ${formatDuration(manga.durationMs)}"
                            textSize = 12f
                            setTextColor(0xFFDCD6EF.toInt())
                        })
                        row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
                        column.addView(row, LinearLayout.LayoutParams(-1, -2))
                        if (!large) staggeredRows += row
                    }
                    storyTopMangaRows = staggeredRows
                }
            }
            3 -> {
                line("YOUR READING MIX", 14f, true, 0xFFE8D9FF.toInt())
                if (!s.hasEnoughHistory) {
                    line("Keep reading, your Moonlog is just getting started.", 25f, true)
                } else {
                    line("${number(s.mangaCount)}", 48f, true)
                    line("MANGA CHAPTERS", 18f)
                    detail("${number(s.novelCount)} LIGHT-NOVEL CHAPTERS")
                    detail("${number(s.unknownCount)} CHAPTERS WITH UNKNOWN TYPE")
                    detail("You explored ${number(s.seriesCount)} different series.")
                    detail("YOUR GENRES")
                    if (s.topGenres.isEmpty()) detail("Genre discoveries appear when sources provide tags.")
                    s.topGenres.take(4).forEachIndexed { i, pair -> detail("${i + 1}. ${pair.first} · ${pair.second}") }
                }
            }
            4 -> {
                line("YOUR READING PERSONALITY", 14f, true, 0xFFE8D9FF.toInt())
                if (!s.hasEnoughHistory && !s.personalityIsEstimated) {
                    line("Keep reading,", 31f, true)
                    line("your Moonlog is just getting started.", 22f, true)
                    detail("Your reading personality will reveal itself as your local reading history grows.")
                } else {
                    line(s.personality.name, 34f, true)
                    detail(s.personality.description)
                    line(s.personality.stat, 18f, true, 0xFFE8D9FF.toInt())
                    if (s.personalityIsEstimated) detail("An estimate based only on saved History chapter progress. Exact reading-pattern stats begin with this Moonlog.")
                }
            }
            5 -> {
                line("UNDER THE SAME MOON", 14f, true, 0xFFE8D9FF.toInt())
                line("☾  ✦  ☽", 48f, true)
                line("Your year, in moonlight", 24f, true)
                detail("Each moon marks a day. Brighter moons mean more completed chapters.")
                if (!s.hasTimestampHistory) {
                    detail("Older imported sessions have timestamps, but older chapter-completion times were not recorded.")
                } else {
                    s.months.take(5).forEach { (month, days) -> detail("$month  ${days.joinToString(" ")}") }
                    if (s.months.size > 5) detail("The full moon calendar is waiting in your detailed Moonlog dashboard.")
                }
            }
            else -> {
                line("UNTIL THE NEXT CHAPTER", 14f, true, 0xFFE8D9FF.toInt())
                line("Thanks for reading with Tsuki.", 28f, true)
                line("${number(s.chapters)}", 58f, true)
                line("chapters completed in ${s.year}", 18f)
                if (s.hasEnoughHistory || s.personalityIsEstimated) {
                    detail("Your reader identity: ${s.personality.name}")
                    detail(s.personality.stat)
                    if (s.personalityIsEstimated) detail("Estimated from saved History progress. Exact stats start with this Moonlog.")
                } else detail("Keep reading, your Moonlog is just getting started.")
                line("✦  MADE LOCALLY WITH TSUKI  ✦", 12f, true, 0xFFE8D9FF.toInt())
            }
        }
        val scroll = ScrollView(this).apply { isFillViewport = true }
        scroll.addView(column, ViewGroup.LayoutParams(-1, -2))
        frame.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        return frame
    }

    private fun animateStoryStats(s: Summary) {
        if (storyCountViews.size < 3) return
        storyCountViews.forEach { it.text = "0" }
        animateCount(storyCountViews[0], s.chapters, 1050L)
        animateCount(storyCountViews[1], s.pages, 900L, " pages viewed")
        animateCount(storyCountViews[2], s.sessions, 850L, " reading sessions")
    }

    private fun animateTopMangaRows() {
        storyTopMangaRows.forEachIndexed { index, row ->
            row.animate().cancel()
            row.alpha = 0f
            row.translationX = dp(24).toFloat()
            row.postDelayed({
                if (row.isAttachedToWindow) row.animate().alpha(1f).translationX(0f).setDuration(230L).start()
            }, (index * 100L).coerceAtMost(400L))
        }
    }

    private fun animateCount(view: TextView, target: Int, duration: Long, suffix: String = "") {
        ValueAnimator.ofInt(0, target.coerceAtLeast(0)).apply {
            this.duration = duration
            addUpdateListener { view.text = number(it.animatedValue as Int) + suffix }
            start()
        }
    }

    private fun loadCachedCover(view: ImageView, url: String?) {
        view.setImageDrawable(null)
        if (url.isNullOrBlank()) return
        val request = ImageRequest.Builder(this)
            .data(url)
            // Covers may not have been loaded elsewhere yet. Allow Coil to fetch
            // them once and cache the result for later Moonlog visits.
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .target(ImageViewTarget(view))
            .build()
        imageLoader.enqueue(request)
    }

    private fun shareStoryPages(s: Summary) {
        lifecycleScope.launch {
            val pages = (0 until 7).map { storyPage(it, s) }
            val topManga = if (s.mangaCount == 0 && s.legacyTopManga.isNotEmpty()) s.legacyTopManga else s.topManga

            // Resolve the top-manga covers before drawing the story page so exported
            // PNGs contain the same artwork as the on-screen recap when available.
            val coverDrawables = withContext(Dispatchers.IO) {
                val loaded = ArrayList<android.graphics.drawable.Drawable?>(topManga.size)
                for (manga in topManga) {
                    val url = manga.coverUrl?.takeIf(String::isNotBlank)
                    val drawable = if (url == null) null else try {
                        imageLoader.execute(ImageRequest.Builder(this@MoonlogActivity).data(url).build()).drawable
                    } catch (_: Exception) {
                        null
                    }
                    loaded += drawable
                }
                loaded
            }
            val coverViews = ArrayList<ImageView>()
            fun collectImages(view: View) {
                if (view is ImageView) coverViews += view
                if (view is ViewGroup) {
                    for (index in 0 until view.childCount) collectImages(view.getChildAt(index))
                }
            }
            pages.getOrNull(2)?.let(::collectImages)
            withContext(Dispatchers.Main) {
                coverViews.forEachIndexed { index, image ->
                    image.setImageDrawable(coverDrawables.getOrNull(index))
                }
            }

            val sharedUris = ArrayList<Uri>(pages.size)
            pages.forEachIndexed { index, page ->
                val bitmap = withContext(Dispatchers.Main) {
                    val width = 1080
                    val height = 1920
                    page.measure(
                        View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
                    )
                    page.layout(0, 0, width, height)
                    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
                        page.draw(Canvas(it))
                    }
                }
                val file = File(cacheDir, "moonlog-${s.year}-story-${index + 1}.png")
                withContext(Dispatchers.IO) {
                    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                }
                bitmap.recycle()
                sharedUris += FileProvider.getUriForFile(this@MoonlogActivity, "$packageName.files", file)
            }

            val sendIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/png"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, sharedUris)
                clipData = ClipData.newUri(contentResolver, "Moonlog story pages", sharedUris.first()).apply {
                    sharedUris.drop(1).forEach { addItem(ClipData.Item(it)) }
                }
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(sendIntent, getString(R.string.moonlog_share)))
        }
    }

    private fun addSection(value: String) = addText(value, 19f, true)
    private fun addText(value: String, size: Float, bold: Boolean = false) {
        content.addView(textView(value, size, bold), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(if (bold) 16 else 6)
            bottomMargin = dp(2)
        })
    }
    private fun textView(value: String, size: Float, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setTextColor(resolveColor(com.google.android.material.R.attr.colorOnSurface))
    }
    private fun card() = MaterialCardView(this).apply {
        radius = dp(16).toFloat()
        cardElevation = dp(1).toFloat()
        setCardBackgroundColor(resolveColor(com.google.android.material.R.attr.colorSurfaceVariant))
    }
    private fun resolveColor(attr: Int): Int {
        val typed = theme.obtainStyledAttributes(intArrayOf(attr))
        return try { typed.getColor(0, 0xFF222222.toInt()) } finally { typed.recycle() }
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun number(value: Int) = NumberFormat.getIntegerInstance().format(value)
    private fun formatDuration(ms: Long): String {
        if (ms <= 0L) return "0m"
        val hours = ms / 3_600_000L
        return if (hours >= 1) "${hours}h ${(ms / 60_000L) % 60}m" else "${max(1L, ms / 60_000L)}m"
    }
    private fun safeTitle(value: String) = if (value.isBlank()) "Not yet set" else value
    private fun signed(value: Int) = if (value >= 0) "+${number(value)}" else number(value)
    private fun signedDuration(value: Long) = if (value == 0L) "0m" else (if (value > 0) "+" else "-") + formatDuration(kotlin.math.abs(value))

    private companion object { const val MIN_MOONLOG_YEAR = 2026 }

    private data class MoonlogTopManga(val mangaId: Long, val title: String, val chapters: Int, val sessions: Int, val durationMs: Long, val coverUrl: String?)

    private data class Summary(
        val year: Int, val chapters: Int, val pages: Int, val durationMs: Long, val sessions: Int,
        val mangaCount: Int, val novelCount: Int, val unknownCount: Int, val seriesCount: Int,
        val sourceCount: Int, val topSeries: List<Pair<String, Int>>, val topManga: List<MoonlogTopManga>,
        val legacyTopManga: List<MoonlogTopManga>, val topSources: List<Pair<String, Int>>,
        val longestStreak: Int, val busiestDay: String, val busiestMonth: String, val personality: MoonlogPersonality,
        val personalityIsEstimated: Boolean,
        val topGenres: List<Pair<String, Int>>, val finishedSeriesCount: Int, val abandonedSeriesCount: Int,
        val previousYearPages: Int, val previousYearDurationMs: Long,
        val importedSessionCount: Int,
        val biggestBingeMs: Long, val firstSeries: String, val lastSeries: String,
        val months: List<Pair<String, List<String>>>, val previousYearChapters: Int,
        val legacyEstimatedChapters: Int, val legacySeriesCount: Int,
        val hasEnoughHistory: Boolean, val hasTimestampHistory: Boolean,
    ) {
        companion object {
            fun build(year: Int, events: List<ReadingEventEntity>, sessions: List<ReadingSessionEntity>, previous: List<ReadingEventEntity>, previousSessions: List<ReadingSessionEntity>, legacyProgress: List<LegacyProgressEntity>, coverUrls: Map<Long, String?>): Summary {
                val (yearStart, yearEnd) = MoonlogAnalytics.calendarYearBounds(year)
                val series = sessions.groupingBy { it.seriesTitle }.eachCount().entries.sortedByDescending { it.value }
                val genres = events.flatMap { it.genreTags.split(31.toChar()).map { it.trim() }.filter { it.isNotBlank() } }
                    .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
                val eventsByManga = events.groupBy { it.mangaId }
                val seriesStates = eventsByManga.mapValues { (_, records) -> records.lastOrNull()?.seriesState ?: "UNKNOWN" }
                val finishedSeries = seriesStates.values.count { it == "FINISHED" }
                val abandonedSeries = seriesStates.values.count { it == "ABANDONED" }
                val sources = sessions.groupingBy { it.sourceTitle }.eachCount().entries.sortedByDescending { it.value }
                val dayCounts = sessions.groupingBy { Calendar.getInstance().apply { timeInMillis = it.startedAt }.get(Calendar.DAY_OF_WEEK) }.eachCount()
                val dayNames = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
                val monthCounts = sessions.groupingBy { Calendar.getInstance().apply { timeInMillis = it.startedAt }.get(Calendar.MONTH) }.eachCount()
                val busiestMonthIndex = monthCounts.maxByOrNull { it.value }?.key ?: 0
                val monthNames = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
                val days = sessions.map {
                    Calendar.getInstance().apply { timeInMillis = it.startedAt }.run {
                        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0); timeInMillis
                    }
                }.toSet().sorted()
                var streak = 0
                var best = 0
                var previousDay = Long.MIN_VALUE
                days.forEach { day ->
                    val expectedNext = if (previousDay == Long.MIN_VALUE) Long.MIN_VALUE else Calendar.getInstance().apply { timeInMillis = previousDay; add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
                    streak = if (previousDay == Long.MIN_VALUE || day == expectedNext) streak + 1 else 1
                    best = max(best, streak)
                    previousDay = day
                }
                val seriesIds = (events.map { it.mangaId } + sessions.map { it.mangaId }).distinct()
                val exactPersonality = MoonlogPersonalityPicker.choose(events, sessions, seriesIds.size)
                val estimatedChapters = legacyProgress.sumOf { it.estimatedChapters }
                val estimatedTopShare = if (estimatedChapters == 0) 0.0 else
                    (legacyProgress.maxOfOrNull { it.estimatedChapters } ?: 0).toDouble() / estimatedChapters
                val estimatedPersonality = when {
                    legacyProgress.size >= 12 -> MoonlogPersonality(
                        "The Explorer",
                        "Your saved History shows a wide reading trail, with progress spread across many different series.",
                        "Estimated progress across ${legacyProgress.size} series.",
                    )
                    estimatedTopShare >= 0.45 -> MoonlogPersonality(
                        "The Loyal Reader",
                        "Your saved History points to one story holding a special place in your reading journey.",
                        "About ${(estimatedTopShare * 100).toInt()}% of your estimated chapters belong to your most-read series.",
                    )
                    else -> MoonlogPersonality(
                        "The Steady Reader",
                        "Your saved History shows a reading journey built across several stories, one chapter at a time.",
                        "About ${NumberFormat.getIntegerInstance().format(estimatedChapters)} chapters estimated across ${legacyProgress.size} series.",
                    )
                }
                val personalityIsEstimated = events.isEmpty() && sessions.isEmpty() && legacyProgress.isNotEmpty()
                val personality = if (personalityIsEstimated) estimatedPersonality else exactPersonality
                val eventDayCounts = events.groupingBy { event ->
                    Calendar.getInstance().apply { timeInMillis = event.occurredAt }.run {
                        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0); timeInMillis
                    }
                }.eachCount()
                val monthGrid = (0..11).map { month ->
                    val cal = Calendar.getInstance().apply { clear(); set(year, month, 1) }
                    val count = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val cells = (1..count).map { day ->
                        val date = Calendar.getInstance().apply { clear(); set(year, month, day) }.timeInMillis
                        val n = eventDayCounts[date] ?: 0
                        when { n == 0 -> "·"; n == 1 -> "🌑"; n <= 3 -> "🌒"; n <= 6 -> "🌓"; else -> "🌕" }
                    }
                    monthNames[month] to cells
                }
                val mangaEvents = events.filter { it.contentType == "MANGA" }
                val mangaSessionsById = sessions.filter { it.contentType == "MANGA" }.groupBy { it.mangaId }
                val mangaEventsById = mangaEvents.groupBy { it.mangaId }
                val chapterCounts = mangaEvents.groupingBy { it.mangaId }.eachCount()
                val mangaIds = (mangaEventsById.keys + mangaSessionsById.keys).distinct()
                val topManga = mangaIds.map { id ->
                    val seriesEvents = mangaEventsById[id].orEmpty()
                    val mangaSessions = mangaSessionsById[id].orEmpty()
                    MoonlogTopManga(
                        id,
                        seriesEvents.firstOrNull()?.seriesTitle ?: mangaSessions.firstOrNull()?.seriesTitle ?: "Unknown series",
                        chapterCounts[id] ?: 0,
                        mangaSessions.size,
                        mangaSessions.sumOf { it.durationMs.coerceAtLeast(0L) },
                        coverUrls[id],
                    )
                }.sortedWith(
                    compareByDescending<MoonlogTopManga> { if (mangaEvents.isNotEmpty()) it.chapters else it.sessions }
                        .thenByDescending { it.sessions }
                ).take(5)
                val legacyTopManga = legacyProgress.sortedByDescending { it.estimatedChapters }.take(5).map { item ->
                    MoonlogTopManga(item.mangaId, item.seriesTitle, item.estimatedChapters, 0, 0L, coverUrls[item.mangaId])
                }
                val hasEnoughHistory = events.size >= 3 || sessions.size >= 3
                return Summary(
                    year, events.size, sessions.sumOf { it.pagesRead },
                    sessions.sumOf { MoonlogAnalytics.durationWithinYear(it.startedAt, it.endedAt, yearStart, yearEnd) }, sessions.size,
                    events.count { it.contentType == "MANGA" }, events.count { it.contentType == "NOVEL" },
                    events.count { it.contentType == "UNKNOWN" }, (events.map { it.mangaId } + sessions.map { it.mangaId }).distinct().size,
                    (events.map { it.sourceTitle } + sessions.map { it.sourceTitle }).distinct().size,
                    series.take(5).map { it.key to it.value }, topManga, legacyTopManga, sources.take(5).map { it.key to it.value },
                    best, if (dayCounts.isEmpty()) "Not yet set" else dayNames[(dayCounts.maxByOrNull { it.value }!!.key) - 1],
                    if (monthCounts.isEmpty()) "Not yet set" else monthNames[busiestMonthIndex], personality, personalityIsEstimated,
                    genres.take(5).map { it.key to it.value }, finishedSeries, abandonedSeries,
                    previousSessions.sumOf { it.pagesRead },
                    previousSessions.sumOf { MoonlogAnalytics.durationWithinYear(it.startedAt, it.endedAt, MoonlogAnalytics.calendarYearBounds(year - 1).first, yearStart) },
                    sessions.count { it.legacyKey != null },
                    sessions.maxOfOrNull { MoonlogAnalytics.durationWithinYear(it.startedAt, it.endedAt, yearStart, yearEnd) } ?: 0L,
                    events.firstOrNull()?.seriesTitle.orEmpty(), events.lastOrNull()?.seriesTitle.orEmpty(), monthGrid, previous.size,
                    legacyProgress.sumOf { it.estimatedChapters }, legacyProgress.size,
                    hasEnoughHistory, events.isNotEmpty(),
                )
            }
        }
    }
}
