package io.github.space4414.tsuki.core.ui.list

import android.view.View

fun interface OnListItemClickListener<I> {

	fun onItemClick(item: I, view: View)

	fun onItemLongClick(item: I, view: View): Boolean = false

	fun onItemContextClick(item: I, view: View): Boolean = onItemLongClick(item, view)
}
