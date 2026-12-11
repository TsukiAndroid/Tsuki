package io.github.landwarderer.futon.moonlight.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.image.ui.CoverImageView
import org.koitharu.kotatsu.parsers.model.Manga

/** One card in a Home carousel. [badge] is the small pill on the cover (e.g. "+3"). */
data class ShelfItem(
    val manga: Manga,
    val badge: String? = null,
    val subtitle: String? = null,
)

/** Horizontal carousel of rounded cover cards, used by the Home sections. */
class ShelfAdapter(
    private val onClick: (Manga) -> Unit,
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
            .inflate(R.layout.item_moonlight_shelf_manga, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position], onClick)
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {

        private val cover: CoverImageView = view.findViewById(R.id.shelf_cover)
        private val badge: TextView = view.findViewById(R.id.shelf_badge)
        private val title: TextView = view.findViewById(R.id.shelf_title)
        private val subtitle: TextView = view.findViewById(R.id.shelf_subtitle)

        fun bind(item: ShelfItem, onClick: (Manga) -> Unit) {
            val manga = item.manga
            cover.setImageAsync(manga.coverUrl, manga)
            title.text = manga.title
            badge.text = item.badge
            badge.isVisible = !item.badge.isNullOrEmpty()
            subtitle.text = item.subtitle
            subtitle.isVisible = !item.subtitle.isNullOrEmpty()
            itemView.contentDescription = manga.title
            itemView.setOnClickListener { onClick(manga) }
        }
    }
}
