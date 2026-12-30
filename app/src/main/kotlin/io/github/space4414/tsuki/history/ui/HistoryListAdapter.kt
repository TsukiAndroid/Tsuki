package io.github.space4414.tsuki.history.ui

import android.content.Context
import io.github.space4414.tsuki.core.ui.list.fastscroll.FastScroller
import io.github.space4414.tsuki.list.ui.adapter.MangaListAdapter
import io.github.space4414.tsuki.list.ui.adapter.MangaListListener
import io.github.space4414.tsuki.list.ui.size.ItemSizeResolver

class HistoryListAdapter(
	listener: MangaListListener,
	sizeResolver: ItemSizeResolver,
) : MangaListAdapter(listener, sizeResolver), FastScroller.SectionIndexer {

	override fun getSectionText(context: Context, position: Int): CharSequence? {
		return findHeader(position)?.getText(context)
	}
}
