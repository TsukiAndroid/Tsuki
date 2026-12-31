package io.github.space4414.tsuki.tracker.ui.feed.adapter

import android.content.Context
import io.github.space4414.tsuki.core.ui.BaseListAdapter
import io.github.space4414.tsuki.core.ui.list.OnListItemClickListener
import io.github.space4414.tsuki.core.ui.list.fastscroll.FastScroller
import io.github.space4414.tsuki.list.ui.adapter.ListItemType
import io.github.space4414.tsuki.list.ui.adapter.MangaListListener
import io.github.space4414.tsuki.list.ui.adapter.emptyStateListAD
import io.github.space4414.tsuki.list.ui.adapter.errorFooterAD
import io.github.space4414.tsuki.list.ui.adapter.errorStateListAD
import io.github.space4414.tsuki.list.ui.adapter.listHeaderAD
import io.github.space4414.tsuki.list.ui.adapter.loadingFooterAD
import io.github.space4414.tsuki.list.ui.adapter.loadingStateAD
import io.github.space4414.tsuki.list.ui.adapter.quickFilterAD
import io.github.space4414.tsuki.list.ui.model.ListModel
import io.github.space4414.tsuki.list.ui.size.ItemSizeResolver
import io.github.space4414.tsuki.tracker.ui.feed.model.FeedItem

class FeedAdapter(
	listener: MangaListListener,
	sizeResolver: ItemSizeResolver,
	feedClickListener: OnListItemClickListener<FeedItem>,
) : BaseListAdapter<ListModel>(), FastScroller.SectionIndexer {

	init {
		addDelegate(ListItemType.FEED, feedItemAD(feedClickListener))
		addDelegate(
			ListItemType.MANGA_NESTED_GROUP,
			updatedMangaAD(
				sizeResolver = sizeResolver,
				listener = listener,
				headerClickListener = listener,
			),
		)
		addDelegate(ListItemType.FOOTER_LOADING, loadingFooterAD())
		addDelegate(ListItemType.STATE_LOADING, loadingStateAD())
		addDelegate(ListItemType.FOOTER_ERROR, errorFooterAD(listener))
		addDelegate(ListItemType.STATE_ERROR, errorStateListAD(listener))
		addDelegate(ListItemType.HEADER, listHeaderAD(listener))
		addDelegate(ListItemType.STATE_EMPTY, emptyStateListAD(listener))
		addDelegate(ListItemType.QUICK_FILTER, quickFilterAD(listener))
	}

	override fun getSectionText(context: Context, position: Int): CharSequence? {
		return findHeader(position)?.getText(context)
	}
}
