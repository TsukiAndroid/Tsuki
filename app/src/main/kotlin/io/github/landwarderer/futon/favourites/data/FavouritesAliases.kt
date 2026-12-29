package io.github.landwarderer.futon.favourites.data

import io.github.space4414.tsuki.favourites.data.toFavouriteCategory as toFavouriteCategoryNew
import io.github.space4414.tsuki.favourites.data.toManga as toMangaNew
import io.github.space4414.tsuki.favourites.data.toMangaList as toMangaListNew

typealias FavouriteCategoriesDao = io.github.space4414.tsuki.favourites.data.FavouriteCategoriesDao
typealias FavouriteCategoryEntity = io.github.space4414.tsuki.favourites.data.FavouriteCategoryEntity
typealias FavouriteEntity = io.github.space4414.tsuki.favourites.data.FavouriteEntity
typealias FavouriteManga = io.github.space4414.tsuki.favourites.data.FavouriteManga
typealias FavouritesDao = io.github.space4414.tsuki.favourites.data.FavouritesDao

fun FavouriteCategoryEntity.toFavouriteCategory(id: Long = categoryId.toLong()) =
    this.toFavouriteCategoryNew(id)

fun FavouriteManga.toManga() = this.toMangaNew()

fun Collection<FavouriteManga>.toMangaList() = this.toMangaListNew()
