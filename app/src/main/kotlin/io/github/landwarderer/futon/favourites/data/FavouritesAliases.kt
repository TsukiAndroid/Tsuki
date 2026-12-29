package io.github.landwarderer.futon.favourites.data

typealias FavouriteCategoriesDao = io.github.space4414.tsuki.favourites.data.FavouriteCategoriesDao
typealias FavouriteCategoryEntity = io.github.space4414.tsuki.favourites.data.FavouriteCategoryEntity
typealias FavouriteEntity = io.github.space4414.tsuki.favourites.data.FavouriteEntity
typealias FavouriteManga = io.github.space4414.tsuki.favourites.data.FavouriteManga
typealias FavouritesDao = io.github.space4414.tsuki.favourites.data.FavouritesDao

fun FavouriteCategoryEntity.toFavouriteCategory(id: Long = categoryId.toLong()) =
    io.github.space4414.tsuki.favourites.data.toFavouriteCategory(this, id)

fun FavouriteManga.toManga() =
    io.github.space4414.tsuki.favourites.data.toManga(this)

fun Collection<FavouriteManga>.toMangaList() =
    io.github.space4414.tsuki.favourites.data.toMangaList(this)
