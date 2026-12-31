package io.github.space4414.tsuki.history.domain.model

import io.github.space4414.tsuki.core.model.MangaHistory
import org.koitharu.kotatsu.parsers.model.Manga

data class MangaWithHistory(
	val manga: Manga,
	val history: MangaHistory
)
