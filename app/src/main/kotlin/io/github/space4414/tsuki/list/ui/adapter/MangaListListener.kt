package io.github.space4414.tsuki.list.ui.adapter

import android.view.View
import io.github.space4414.tsuki.core.ui.widgets.TipView

interface MangaListListener : MangaDetailsClickListener, ListStateHolderListener, ListHeaderClickListener,
	TipView.OnButtonClickListener, QuickFilterClickListener {

	fun onFilterClick(view: View?)
}
