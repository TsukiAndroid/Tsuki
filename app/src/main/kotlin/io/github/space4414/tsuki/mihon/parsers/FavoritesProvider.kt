package io.github.space4414.tsuki.mihon.parsers

import io.github.space4414.tsuki.mihon.parsers.model.Content

interface FavoritesProvider {

    suspend fun fetchFavorites(): List<Content>
}
