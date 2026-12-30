package io.github.space4414.tsuki.favourites.domain.model

import io.github.space4414.tsuki.core.model.MangaSource

data class Cover(
	val url: String?,
	val source: String,
) {
	val mangaSource by lazy { MangaSource(source) }
}
