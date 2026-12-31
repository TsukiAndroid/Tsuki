package io.github.space4414.tsuki.list.ui.adapter

import android.view.View
import io.github.space4414.tsuki.list.ui.model.ListHeader

interface ListHeaderClickListener {

	fun onListHeaderClick(item: ListHeader, view: View)
}
