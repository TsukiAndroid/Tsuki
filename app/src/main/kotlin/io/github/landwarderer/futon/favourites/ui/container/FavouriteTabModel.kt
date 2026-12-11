package io.github.landwarderer.futon.favourites.ui.container

import io.github.landwarderer.futon.list.ui.model.ListModel

data class FavouriteTabModel(
	val id: Long,
	val title: String?,
	val mangaCount: Int = 0,
) : ListModel {

	override fun areItemsTheSame(other: ListModel): Boolean {
		return other is FavouriteTabModel && other.id == id
	}
}
