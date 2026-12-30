package io.github.space4414.tsuki.tracker.ui.feed.adapter

import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.landwarderer.futon.R
import io.github.space4414.tsuki.core.ui.BaseListAdapter
import io.github.space4414.tsuki.core.ui.list.OnListItemClickListener
import io.github.landwarderer.futon.databinding.ItemListGroupBinding
import io.github.space4414.tsuki.list.ui.adapter.ListHeaderClickListener
import io.github.space4414.tsuki.list.ui.adapter.ListItemType
import io.github.space4414.tsuki.list.ui.adapter.mangaGridItemAD
import io.github.space4414.tsuki.list.ui.model.ListHeader
import io.github.space4414.tsuki.list.ui.model.ListModel
import io.github.space4414.tsuki.list.ui.model.MangaListModel
import io.github.space4414.tsuki.list.ui.size.ItemSizeResolver
import io.github.space4414.tsuki.tracker.ui.feed.model.UpdatedMangaHeader

fun updatedMangaAD(
	sizeResolver: ItemSizeResolver,
	listener: OnListItemClickListener<MangaListModel>,
	headerClickListener: ListHeaderClickListener,
) = adapterDelegateViewBinding<UpdatedMangaHeader, ListModel, ItemListGroupBinding>(
	{ layoutInflater, parent -> ItemListGroupBinding.inflate(layoutInflater, parent, false) },
) {

	val adapter = BaseListAdapter<ListModel>()
		.addDelegate(ListItemType.MANGA_GRID, mangaGridItemAD(sizeResolver, listener))
	binding.recyclerView.adapter = adapter
	binding.buttonMore.setOnClickListener { v ->
		headerClickListener.onListHeaderClick(ListHeader(0, payload = item), v)
	}
	binding.textViewTitle.setText(R.string.updates)
	binding.buttonMore.setText(R.string.more)

	bind {
		adapter.items = item.list
	}
}
