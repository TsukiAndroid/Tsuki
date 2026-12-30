package io.github.space4414.tsuki.core.parser

import io.github.space4414.tsuki.core.parser.EmptyMangaRepository

import io.github.space4414.tsuki.core.cache.MemoryContentCache
import io.github.space4414.tsuki.core.model.TestMangaSource
import org.koitharu.kotatsu.parsers.MangaLoaderContext

@Suppress("unused")
class TestMangaRepository(
	private val loaderContext: MangaLoaderContext,
	cache: MemoryContentCache
) : EmptyMangaRepository(TestMangaSource)
