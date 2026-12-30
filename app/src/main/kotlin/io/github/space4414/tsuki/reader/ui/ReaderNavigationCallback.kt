package io.github.space4414.tsuki.reader.ui

import io.github.space4414.tsuki.bookmarks.domain.Bookmark
import org.koitharu.kotatsu.parsers.model.MangaChapter
import io.github.space4414.tsuki.reader.ui.pager.ReaderPage

interface ReaderNavigationCallback {

	fun onPageSelected(page: ReaderPage): Boolean

	fun onChapterSelected(chapter: MangaChapter): Boolean

	fun onBookmarkSelected(bookmark: Bookmark): Boolean = onPageSelected(
		ReaderPage(bookmark.toMangaPage(), bookmark.page, bookmark.chapterId),
	)
}
