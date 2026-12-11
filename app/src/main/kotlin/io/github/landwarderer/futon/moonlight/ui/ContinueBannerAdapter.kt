package io.github.landwarderer.futon.moonlight.ui

import android.animation.ValueAnimator
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.color.MaterialColors
import com.google.android.material.progressindicator.LinearProgressIndicator
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.history.domain.model.MangaWithHistory
import io.github.landwarderer.futon.image.ui.CoverImageView
import org.koitharu.kotatsu.parsers.model.Manga
import kotlin.math.roundToInt

private const val KEN_BURNS_MS = 16_000L
private const val KEN_BURNS_ZOOM = 0.15f

/**
 * Pages of the home "continue reading" banner: blurred cover as the banner,
 * a sharp cover card, title, progress and a small Resume button.
 */
class ContinueBannerAdapter(
    private val onResume: (Manga) -> Unit,
    private val onDetails: (Manga) -> Unit,
) : RecyclerView.Adapter<ContinueBannerAdapter.Holder>() {

    private var items: List<MangaWithHistory> = emptyList()
    private var selectedPosition = 0
    private var animationsOn = false

    init {
        setHasStableIds(true)
    }

    fun submit(newItems: List<MangaWithHistory>) {
        if (newItems == items) return
        items = newItems
        notifyDataSetChanged()
    }

    /** Starts the slow zoom on the selected page only and stops it everywhere else. */
    fun applyAnimations(recycler: RecyclerView, selected: Int, enabled: Boolean) {
        selectedPosition = selected
        animationsOn = enabled
        for (i in 0 until recycler.childCount) {
            val holder = recycler.getChildViewHolder(recycler.getChildAt(i)) as? Holder ?: continue
            if (enabled && holder.bindingAdapterPosition == selected) {
                holder.startKenBurns()
            } else {
                holder.stopKenBurns()
            }
        }
    }

    override fun getItemCount(): Int = items.size

    override fun getItemId(position: Int): Long = items[position].manga.id

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_moonlight_continue_banner, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.stopKenBurns()
        holder.bind(items[position], onResume, onDetails)
        if (animationsOn && position == selectedPosition && holder.itemView.isAttachedToWindow) {
            holder.startKenBurns()
        }
    }

    override fun onViewAttachedToWindow(holder: Holder) {
        super.onViewAttachedToWindow(holder)
        if (animationsOn && holder.bindingAdapterPosition == selectedPosition) {
            holder.startKenBurns()
        }
    }

    override fun onViewDetachedFromWindow(holder: Holder) {
        holder.stopKenBurns()
        super.onViewDetachedFromWindow(holder)
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {

        private val banner: BannerImageView = view.findViewById(R.id.banner)
        private val fade: View = view.findViewById(R.id.banner_fade)
        private val coverCard: View = view.findViewById(R.id.banner_cover_card)
        private val cover: CoverImageView = view.findViewById(R.id.banner_cover)
        private val title: TextView = view.findViewById(R.id.banner_title)
        private val subtitle: TextView = view.findViewById(R.id.banner_subtitle)
        private val progress: LinearProgressIndicator = view.findViewById(R.id.banner_progress)
        private val resume: View = view.findViewById(R.id.banner_resume)

        private var kenBurns: ValueAnimator? = null

        init {
            // The bottom of the banner fades into the page background.
            // Built in code because the "transparent" end needs the same RGB
            // as the page color (an XML gradient would go grey in light mode).
            val bg = MaterialColors.getColor(view, android.R.attr.colorBackground)
            fade.background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    ColorUtils.setAlphaComponent(bg, 0),
                    ColorUtils.setAlphaComponent(bg, 128),
                    bg,
                    bg,
                    bg,
                ),
            )
        }

        fun bind(item: MangaWithHistory, onResume: (Manga) -> Unit, onDetails: (Manga) -> Unit) {
            val manga = item.manga
            banner.setBannerAsync(manga.largeCoverUrl ?: manga.coverUrl, manga)
            cover.setImageAsync(manga.coverUrl, manga)
            title.text = manga.title

            val context = itemView.context
            val percent = item.history.percent
            val progressKnown = percent in 0f..1f
            val parts = ArrayList<String>(2)
            if (progressKnown) {
                parts += context.getString(R.string.home_banner_progress, (percent * 100f).roundToInt())
            }
            if (item.history.chaptersCount > 0) {
                parts += context.getString(R.string.home_banner_chapters, item.history.chaptersCount)
            }
            subtitle.text = parts.joinToString(" \u00B7 ")
            subtitle.isVisible = parts.isNotEmpty()
            progress.isVisible = progressKnown
            if (progressKnown) {
                progress.setProgressCompat((percent * 100f).roundToInt(), false)
            }

            itemView.contentDescription = manga.title
            itemView.setOnClickListener { onResume(manga) }
            resume.setOnClickListener { onResume(manga) }
            coverCard.setOnClickListener { onDetails(manga) }
        }

        fun startKenBurns() {
            if (kenBurns?.isRunning == true) return
            kenBurns?.cancel()
            kenBurns = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = KEN_BURNS_MS
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { animator ->
                    val t = animator.animatedValue as Float
                    val scale = 1f + KEN_BURNS_ZOOM * t
                    banner.scaleX = scale
                    banner.scaleY = scale
                    // Stay inside the zoomed image so no edge ever shows.
                    banner.translationX = -banner.width * (scale - 1f) * 0.4f
                    banner.translationY = -banner.height * (scale - 1f) * 0.25f
                }
                start()
            }
        }

        fun stopKenBurns() {
            kenBurns?.cancel()
            kenBurns = null
            banner.scaleX = 1f
            banner.scaleY = 1f
            banner.translationX = 0f
            banner.translationY = 0f
        }
    }
}

/**
 * Same idea as the transformer in Kujaku: while swiping, the banner moves at
 * a fraction of the page speed, which gives the smooth parallax slide.
 */
class BannerParallaxTransformer : ViewPager2.PageTransformer {

    override fun transformPage(page: View, position: Float) {
        val container = page.findViewById<View>(R.id.banner_container) ?: return
        container.translationX = if (position > -1f && position < 1f) {
            -(position * page.width * 0.8f)
        } else {
            0f
        }
    }
}
