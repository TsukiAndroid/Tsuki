package io.github.space4414.tsuki.favourites.data

import io.github.space4414.tsuki.core.db.entity.toManga
import io.github.space4414.tsuki.core.db.entity.toMangaTags
import io.github.space4414.tsuki.core.model.FavouriteCategory
import io.github.space4414.tsuki.list.domain.ListSortOrder
import java.time.Instant

fun FavouriteCategoryEntity.toFavouriteCategory(id: Long = categoryId.toLong()) = FavouriteCategory(
	id = id,
	title = title,
	sortKey = sortKey,
	order = ListSortOrder(order, ListSortOrder.NEWEST),
	createdAt = Instant.ofEpochMilli(createdAt),
	isTrackingEnabled = track,
	isVisibleInLibrary = isVisibleInLibrary,
)

fun FavouriteManga.toManga() = manga.toManga(tags.toMangaTags(), null)

fun Collection<FavouriteManga>.toMangaList() = map { it.toManga() }
