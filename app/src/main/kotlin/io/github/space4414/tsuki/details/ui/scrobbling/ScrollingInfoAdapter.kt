package io.github.space4414.tsuki.details.ui.scrobbling

import io.github.space4414.tsuki.core.nav.AppRouter
import io.github.space4414.tsuki.core.ui.BaseListAdapter
import io.github.space4414.tsuki.list.ui.model.ListModel

class ScrollingInfoAdapter(
	router: AppRouter,
) : BaseListAdapter<ListModel>() {

	init {
		delegatesManager.addDelegate(scrobblingInfoAD(router))
	}
}
