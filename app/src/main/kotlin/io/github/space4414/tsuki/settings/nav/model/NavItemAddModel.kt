package io.github.space4414.tsuki.settings.nav.model

import io.github.space4414.tsuki.list.ui.model.ListModel

data class NavItemAddModel(
	val canAdd: Boolean,
) : ListModel {

	override fun areItemsTheSame(other: ListModel): Boolean = other is NavItemAddModel
}
