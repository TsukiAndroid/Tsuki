package io.github.space4414.tsuki.settings.sources.catalog

import android.content.Context
import io.github.space4414.tsuki.core.model.getTitle
import io.github.space4414.tsuki.core.ui.BaseListAdapter
import io.github.space4414.tsuki.core.ui.list.OnListItemClickListener
import io.github.space4414.tsuki.core.ui.list.fastscroll.FastScroller
import io.github.space4414.tsuki.list.ui.adapter.ListItemType
import io.github.space4414.tsuki.list.ui.adapter.loadingStateAD
import io.github.space4414.tsuki.list.ui.model.ListModel

class SourcesCatalogAdapter(
	listener: OnListItemClickListener<SourceCatalogItem.Source>,
) : BaseListAdapter<ListModel>(), FastScroller.SectionIndexer {

	init {
		addDelegate(ListItemType.CHAPTER_LIST, sourceCatalogItemSourceAD(listener))
		addDelegate(ListItemType.HINT_EMPTY, sourceCatalogItemHintAD())
		addDelegate(ListItemType.STATE_LOADING, loadingStateAD())
	}

	override fun getSectionText(context: Context, position: Int): CharSequence? {
		return (items.getOrNull(position) as? SourceCatalogItem.Source)?.source?.getTitle(context)?.take(1)
	}
}
