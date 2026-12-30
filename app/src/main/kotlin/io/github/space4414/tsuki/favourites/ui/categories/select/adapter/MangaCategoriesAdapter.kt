package io.github.space4414.tsuki.favourites.ui.categories.select.adapter

import io.github.space4414.tsuki.core.ui.BaseListAdapter
import io.github.space4414.tsuki.core.ui.list.OnListItemClickListener
import io.github.space4414.tsuki.favourites.ui.categories.select.model.MangaCategoryItem
import io.github.space4414.tsuki.list.ui.adapter.ListItemType
import io.github.space4414.tsuki.list.ui.adapter.emptyStateListAD
import io.github.space4414.tsuki.list.ui.adapter.loadingStateAD
import io.github.space4414.tsuki.list.ui.model.ListModel

class MangaCategoriesAdapter(
	clickListener: OnListItemClickListener<MangaCategoryItem>,
) : BaseListAdapter<ListModel>() {

	init {
		addDelegate(ListItemType.NAV_ITEM, mangaCategoryAD(clickListener))
		addDelegate(ListItemType.STATE_LOADING, loadingStateAD())
		addDelegate(ListItemType.STATE_EMPTY, emptyStateListAD(null))
	}
}
