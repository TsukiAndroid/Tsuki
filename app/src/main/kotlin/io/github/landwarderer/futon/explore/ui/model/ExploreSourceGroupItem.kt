package io.github.landwarderer.futon.explore.ui.model

import io.github.landwarderer.futon.list.ui.model.ListModel

data class ExploreSourceGroupItem(
    val titleRes: Int,
    val summary: String,
    val iconRes: Int,
    val actionId: Int,
) : ListModel {
    override fun areItemsTheSame(other: ListModel): Boolean =
        other is ExploreSourceGroupItem && other.actionId == actionId
}
