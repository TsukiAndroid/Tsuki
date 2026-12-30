package io.github.space4414.tsuki.mihon.parsers

import io.github.space4414.tsuki.mihon.parsers.model.Content

interface FavoritesSyncProvider {

    suspend fun addFavorite(manga: Content): Boolean

    suspend fun removeFavorite(manga: Content): Boolean
}
