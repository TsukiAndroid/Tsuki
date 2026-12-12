package io.github.landwarderer.futon.moonlight.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.image.ui.CoverImageView
import io.github.landwarderer.futon.core.ui.widgets.BadgeView
import io.github.landwarderer.futon.core.ui.widgets.IconsView
import io.github.landwarderer.futon.history.ui.util.ReadingProgressView
import org.koitharu.kotatsu.parsers.model.Manga

/** One card in a Home carousel. [badge] is an optional update count. */
data class ShelfItem(
    val manga: Manga,
    val badge: String? = null,
    val subtitle: String? = null,
)

/**
 * Home shelves deliberately inflate Tsuki's regular manga grid card so the
 * redesigned dashboard uses the same cover, title overlay, shape and spacing
 * as the rest of the app.
 */
class ShelfAdapter(
    private val onClick: (Manga) -> Unit,
    private val cardWidthDp: Int = 118,
) : RecyclerView.Adapter<ShelfAdapter.Holder>() {

    private var items: List<ShelfItem> = emptyList()

    init {
        setHasStableIds(true)
    }

    fun submit(newItems: List<ShelfItem>) {
        if (newItems == items) return
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun getItemId(position: Int): Long = items[position].manga.id

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_manga_grid, parent, false)
        val width = (cardWidthDp * parent.resources.displayMetrics.density).toInt()
        view.layoutParams = RecyclerView.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginEnd = (8 * parent.resources.displayMetrics.density).toInt()
        }
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position], onClick)
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val cover: CoverImageView = view.findViewById(R.id.imageView_cover)
        private val title: TextView = view.findViewById(R.id.textView_title)
        private val badge: BadgeView = view.findViewById(R.id.badge)
        private val icons: IconsView = view.findViewById(R.id.iconsView)
        private val progress: ReadingProgressView = view.findViewById(R.id.progressView)

        init {
            cover.layoutParams = cover.layoutParams.apply {
                height = (172 * view.resources.displayMetrics.density).toInt()
            }
        }

        fun bind(item: ShelfItem, onClick: (Manga) -> Unit) {
            val manga = item.manga
            cover.setImageAsync(manga.coverUrl, manga)
            title.text = manga.title
            badge.number = item.badge?.filter(Char::isDigit)?.toIntOrNull() ?: 0
            badge.isVisible = !item.badge.isNullOrEmpty()
            icons.isVisible = false
            progress.isVisible = false
            itemView.contentDescription = buildString {
                append(manga.title)
                item.subtitle?.takeIf(String::isNotBlank)?.let { append(". "); append(it) }
            }
            itemView.setOnClickListener { onClick(manga) }
        }
    }
}
