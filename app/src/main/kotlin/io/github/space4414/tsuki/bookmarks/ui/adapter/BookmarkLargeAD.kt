package io.github.space4414.tsuki.bookmarks.ui.adapter

import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.setContent
import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.space4414.tsuki.bookmarks.domain.Bookmark
import io.github.space4414.tsuki.core.ui.list.AdapterDelegateClickListenerAdapter
import io.github.space4414.tsuki.core.ui.list.OnListItemClickListener
import io.github.space4414.tsuki.databinding.ItemBookmarkLargeBinding
import io.github.space4414.tsuki.list.ui.model.ListModel

fun bookmarkLargeAD(
    clickListener: OnListItemClickListener<Bookmark>,
) = adapterDelegateViewBinding<Bookmark, ListModel, ItemBookmarkLargeBinding>(
    { inflater, parent -> ItemBookmarkLargeBinding.inflate(inflater, parent, false) },
) {
    binding.composeView.setViewCompositionStrategy(
        ViewCompositionStrategy.DisposeOnDetachedFromWindow,
    )
    AdapterDelegateClickListenerAdapter(this, clickListener).attach(itemView)

    bind {
        binding.composeView.setContent {
            BookmarkCard(item)
        }
    }
}
