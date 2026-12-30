package io.github.space4414.tsuki.download.ui.list

import androidx.lifecycle.LifecycleOwner
import io.github.space4414.tsuki.core.ui.BaseListAdapter
import io.github.space4414.tsuki.list.ui.adapter.ListItemType
import io.github.space4414.tsuki.list.ui.adapter.emptyStateListAD
import io.github.space4414.tsuki.list.ui.adapter.listHeaderAD
import io.github.space4414.tsuki.list.ui.adapter.loadingStateAD
import io.github.space4414.tsuki.list.ui.model.ListModel

class DownloadsAdapter(
	lifecycleOwner: LifecycleOwner,
	listener: DownloadItemListener,
) : BaseListAdapter<ListModel>() {

	init {
		addDelegate(ListItemType.DOWNLOAD, downloadItemAD(lifecycleOwner, listener))
		addDelegate(ListItemType.STATE_LOADING, loadingStateAD())
		addDelegate(ListItemType.STATE_EMPTY, emptyStateListAD(null))
		addDelegate(ListItemType.HEADER, listHeaderAD(null))
	}
}
