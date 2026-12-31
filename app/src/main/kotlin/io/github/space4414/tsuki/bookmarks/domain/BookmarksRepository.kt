package io.github.space4414.tsuki.bookmarks.domain

import android.database.SQLException
import androidx.room.withTransaction
import dagger.Reusable
import io.github.space4414.tsuki.bookmarks.data.BookmarkEntity
import io.github.space4414.tsuki.bookmarks.data.toBookmark
import io.github.space4414.tsuki.bookmarks.data.toBookmarks
import io.github.space4414.tsuki.bookmarks.data.toEntity
import io.github.space4414.tsuki.core.db.MangaDatabase
import io.github.space4414.tsuki.core.db.entity.toEntities
import io.github.space4414.tsuki.core.db.entity.toEntity
import io.github.space4414.tsuki.core.db.entity.toManga
import io.github.space4414.tsuki.core.ui.util.ReversibleHandle
import io.github.space4414.tsuki.core.util.ext.mapItems
import io.github.space4414.tsuki.core.util.ext.printStackTraceDebug
import org.koitharu.kotatsu.parsers.model.Manga
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@Reusable
class BookmarksRepository @Inject constructor(
	private val db: MangaDatabase,
) {

	fun observeBookmark(manga: Manga, chapterId: Long, page: Int): Flow<Bookmark?> {
		return db.getBookmarksDao().observe(manga.id, chapterId, page).map { it?.toBookmark(manga) }
	}

	fun observeBookmarks(manga: Manga): Flow<List<Bookmark>> {
		return db.getBookmarksDao().observe(manga.id).mapItems { it.toBookmark(manga) }
	}

	fun observeBookmarks(): Flow<Map<Manga, List<Bookmark>>> {
		return db.getBookmarksDao().observe().map { map ->
			val res = LinkedHashMap<Manga, List<Bookmark>>(map.size)
			for ((k, v) in map) {
				val manga = k.toManga()
				res[manga] = v.toBookmarks(manga)
			}
			res
		}
	}

	suspend fun addBookmark(bookmark: Bookmark) {
		db.withTransaction {
			val tags = bookmark.manga.tags.toEntities()
			db.getTagsDao().upsert(tags)
			db.getMangaDao().upsert(bookmark.manga.toEntity(), tags)
			db.getBookmarksDao().insert(bookmark.toEntity())
			recordCloudChange(bookmark.manga.id, bookmark.pageId, "UPSERT")
		}
	}

	suspend fun updateBookmark(bookmark: Bookmark, imageUrl: String) {
		val entity = bookmark.toEntity().copy(
			imageUrl = imageUrl,
		)
		db.withTransaction {
			db.getBookmarksDao().upsert(listOf(entity))
			recordCloudChange(bookmark.manga.id, bookmark.pageId, "UPSERT")
		}
	}

	suspend fun removeBookmark(mangaId: Long, chapterId: Long, page: Int) {
		db.withTransaction {
			val bookmark = db.getBookmarksDao().findByLocator(mangaId, chapterId, page)
				?: error("Bookmark not found")
			check(db.getBookmarksDao().delete(mangaId, chapterId, page) != 0) {
				"Bookmark not found"
			}
			recordCloudChange(bookmark.mangaId, bookmark.pageId, "DELETE")
		}
	}

	suspend fun removeBookmark(bookmark: Bookmark) {
		removeBookmark(bookmark.manga.id, bookmark.chapterId, bookmark.page)
	}

	suspend fun removeBookmarks(ids: Set<Long>): ReversibleHandle {
		val entities = ArrayList<BookmarkEntity>(ids.size)
		db.withTransaction {
			val dao = db.getBookmarksDao()
			for (pageId in ids) {
				val e = dao.find(pageId)
				if (e != null) {
					entities.add(e)
					recordCloudChange(e.mangaId, e.pageId, "DELETE")
				}
				dao.delete(pageId)
			}
		}
		return BookmarksRestorer(entities)
	}

	private suspend fun recordCloudChange(mangaId: Long, pageId: Long, operation: String) {
		db.getCloudSyncDao().recordChange(
			entityType = "bookmark",
			localId = "$mangaId:$pageId",
			operation = operation,
			changedAt = System.currentTimeMillis(),
		)
	}

	private inner class BookmarksRestorer(
		private val entities: Collection<BookmarkEntity>,
	) : ReversibleHandle {

		override suspend fun reverse() {
			db.withTransaction {
				for (e in entities) {
					try {
						db.getBookmarksDao().insert(e)
						recordCloudChange(e.mangaId, e.pageId, "UPSERT")
					} catch (e: SQLException) {
						e.printStackTraceDebug("BookmarksRepository::reverse")
					}
				}
			}
		}
	}
}
