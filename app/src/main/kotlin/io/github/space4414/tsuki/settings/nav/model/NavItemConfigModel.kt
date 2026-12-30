package io.github.space4414.tsuki.settings.nav.model

import androidx.annotation.StringRes
import io.github.space4414.tsuki.core.prefs.NavItem
import io.github.space4414.tsuki.list.ui.model.ListModel

data class NavItemConfigModel(
	val item: NavItem,
	@StringRes val disabledHintResId: Int,
) : ListModel {

	override fun areItemsTheSame(other: ListModel): Boolean {
		return other is NavItemConfigModel && other.item == item
	}
}
