package io.github.space4414.tsuki.list.ui.model

import io.github.space4414.tsuki.core.ui.widgets.ChipsView
import io.github.space4414.tsuki.list.ui.ListModelDiffCallback

data class QuickFilter(
	val items: List<ChipsView.ChipModel>,
) : ListModel {

	override fun areItemsTheSame(other: ListModel): Boolean = other is QuickFilter

	override fun getChangePayload(previousState: ListModel) = ListModelDiffCallback.PAYLOAD_NESTED_LIST_CHANGED
}
