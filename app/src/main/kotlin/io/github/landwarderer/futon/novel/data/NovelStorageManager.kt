package io.github.landwarderer.futon.novel.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.github.landwarderer.futon.core.model.LocalNovelSource
import io.github.landwarderer.futon.core.parser.MangaDataRepository
import io.github.landwarderer.futon.core.prefs.AppSettings
import io.github.landwarderer.futon.core.util.ext.isFileUri
import io.github.landwarderer.futon.core.util.ext.isReadable
import io.github.landwarderer.futon.core.util.ext.printStackTraceDebug
import io.github.landwarderer.futon.core.util.ext.resolveFile
import io.github.landwarderer.futon.core.util.ext.toFileOrNull
import io.github.landwarderer.futon.novel.data.epub.EpubParser
import io.github.landwarderer.futon.novel.data.pdf.PdfRendererHelper
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaChapter
import org.koitharu.kotatsu.parsers.model.MangaTag
import org.koitharu.kotatsu.parsers.util.longHashCode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NovelStorageManager @Inject constructor(
	@ApplicationContext private val context: Context,
	private val mangaRepository: MangaDataRepository,
	private val settings: AppSettings,
) {

	val novelsDir: File
		get() {
			val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, "novels")
			if (!dir.exists()) dir.mkdirs()
			return dir
		}

	fun getNovelDirectories(): List<File> {
		return (listOf(novelsDir) + settings.userSpecifiedNovelDirectories.toList()).distinct()
	}

	fun addNovelDirectory(dir: File) {
		settings.userSpecifiedNovelDirectories = settings.userSpecifiedNovelDirectories + dir
	}

	fun removeNovelDirectory(dir: File) {
		settings.userSpecifiedNovelDirectories = settings.userSpecifiedNovelDirectories - dir
	}

	suspend fun importNovel(uri: Uri): Manga? = withContext(Dispatchers.IO) {
		try {
			val resolvedFile = (if (uri.isFileUri()) uri.toFileOrNull() else uri.resolveFile(context))
				?.takeIf { it.exists() && it.isReadable() }
			if (resolvedFile != null) {
				return@withContext parseFileToManga(resolvedFile)
			}

			val fileName = queryDisplayName(uri) ?: "novel_${System.currentTimeMillis()}"
			val destFile = File(novelsDir, fileName)

			context.contentResolver.openInputStream(uri)?.use { input ->
				FileOutputStream(destFile).use { output ->
					input.copyTo(output)
				}
			} ?: return@withContext null

			parseFileToManga(destFile)
		} catch (e: CancellationException) {
			throw e
		} catch (e: Exception) {
			e.printStackTraceDebug()
			null
		}
	}

	suspend fun getAllNovels(): List<Manga> = withContext(Dispatchers.IO) {
		val directories = getNovelDirectories()
		val novels = mutableListOf<Manga>()
		val seenPaths = mutableSetOf<String>()

		for (dir in directories) {
			try {
				if (!dir.exists() || !dir.isDirectory || !dir.isReadable()) continue
				val files = dir.listFiles() ?: continue
				for (file in files) {
					if (file.isHidden || file.name.startsWith(".")) continue
					if (!file.isFile || !file.isReadable()) continue
					if (!isSupportedFile(file)) continue
					if (!seenPaths.add(file.absolutePath)) continue

					parseFileToManga(file)?.let { novels.add(it) }
				}
			} catch (e: CancellationException) {
				throw e
			} catch (e: Throwable) {
				e.printStackTraceDebug()
			}
		}
		novels
	}

	/** Writes a sidecar manifest linking an EPUB back to its online novel and chapter IDs. */
	fun writeDownloadManifest(file: File, sourceManga: Manga, chapters: List<MangaChapter>, canonicalMangaId: Long? = null) {
		val sourceChapters = sourceManga.chapters.orEmpty()
		val manifest = JSONObject()
			.put("version", 1)
			.put("sourceMangaId", sourceManga.id)
			.put("canonicalMangaId", canonicalMangaId ?: sourceManga.id)
			.put("sourceUrl", sourceManga.publicUrl)
			.put("title", sourceManga.title)
		val chapterArray = JSONArray()
		for (chapter in chapters) {
			val sourceChapter = sourceChapters.firstOrNull { it.id == chapter.id }
				?: sourceChapters.firstOrNull {
					it.title.normalizedNovelTitle() == chapter.title.normalizedNovelTitle()
				}
			chapterArray.put(
				JSONObject()
					.put("sourceChapterId", sourceChapter?.id ?: chapter.id)
					.put("canonicalChapterId", chapter.id)
					.put("title", chapter.title.orEmpty()),
			)
		}
		manifest.put("chapters", chapterArray)
		val destination = File(file.parentFile, "${file.name}.index.json")
		val temporary = File(destination.parentFile, "${destination.name}.tmp")
		temporary.writeText(manifest.toString())
		check(temporary.renameTo(destination) || (destination.delete() && temporary.renameTo(destination))) {
			"Unable to save novel download index"
		}
	}

	/** Returns original source chapter IDs from manifests, independent of EPUB-local IDs. */
	suspend fun getDownloadedChapterIds(manga: Manga): Set<Long> = withContext(Dispatchers.IO) {
		val result = HashSet<Long>()
		for (directory in getNovelDirectories()) {
			val files = directory.listFiles() ?: continue
			for (file in files) {
				if (!file.isFile || !file.extension.equals("epub", ignoreCase = true)) continue
				val manifestFile = File(file.parentFile, "${file.name}.index.json")
				if (!manifestFile.isFile) continue
				try {
					val manifest = JSONObject(manifestFile.readText())
					val matches = manifest.optLong("sourceMangaId", Long.MIN_VALUE) == manga.id ||
						manifest.optLong("canonicalMangaId", Long.MIN_VALUE) == manga.id ||
						manga.publicUrl.isNotBlank() && manifest.optString("sourceUrl") == manga.publicUrl
					if (!matches) continue
					val chapters = manifest.optJSONArray("chapters") ?: continue
					for (index in 0 until chapters.length()) {
						val chapter = chapters.optJSONObject(index) ?: continue
						if (chapter.has("sourceChapterId")) result.add(chapter.getLong("sourceChapterId"))
						if (chapter.has("canonicalChapterId")) result.add(chapter.getLong("canonicalChapterId"))
					}
				} catch (e: Exception) {
					e.printStackTraceDebug("NovelStorageManager::manifest")
				}
			}
		}
		result
	}

	private fun String?.normalizedNovelTitle(): String = this.orEmpty()
		.trim()
		.lowercase()
		.replace(Regex("\\s+"), " ")

	private suspend fun parseFileToManga(file: File): Manga? {
		return try {
			val isEpub = file.extension.equals("epub", ignoreCase = true)
			val isPdf = file.extension.equals("pdf", ignoreCase = true)
			if (!isEpub && !isPdf) return null

			val title = file.nameWithoutExtension
			val mangaId = file.absolutePath.longHashCode()
			// Local novel URLs are consumed by URI-based storage and reader APIs.
			// Keep the file scheme instead of persisting a bare /storage/... path.
			val fileUri = Uri.fromFile(file).toString()

			val manga = if (isEpub) {
				val epubParser = EpubParser(file)
				val book = epubParser.parseBook()
				val chapters = book?.chapters?.map { ec ->
					MangaChapter(
						id = ec.id,
						title = ec.title,
						number = ec.index.toFloat(),
						volume = 0,
						url = ec.href,
						uploadDate = 0L,
						source = LocalNovelSource,
						scanlator = null,
						branch = null,
					)
				} ?: emptyList()

				Manga(
					id = mangaId,
					title = book?.title ?: title,
					altTitle = null,
					url = fileUri,
					publicUrl = fileUri,
					rating = -1f,
					isNsfw = false,
					coverUrl = "",
					tags = emptySet<MangaTag>(),
					state = null,
					author = book?.author,
					largeCoverUrl = null,
					description = book?.description,
					chapters = chapters,
					source = LocalNovelSource,
				)
			} else {
				val pdfHelper = PdfRendererHelper(file)
				val count = pdfHelper.pageCount
				val chapters = (0 until count).map { pageIdx ->
					MangaChapter(
						id = pageIdx.toLong(),
						title = "Page ${pageIdx + 1}",
						number = (pageIdx + 1).toFloat(),
						volume = 0,
						url = "pdf://page/$pageIdx",
						uploadDate = 0L,
						source = LocalNovelSource,
						scanlator = null,
						branch = null,
					)
				}
				pdfHelper.close()

				Manga(
					id = mangaId,
					title = title,
					altTitle = null,
					url = fileUri,
					publicUrl = fileUri,
					rating = -1f,
					isNsfw = false,
					coverUrl = "",
					tags = emptySet<MangaTag>(),
					state = null,
					author = null,
					largeCoverUrl = null,
					description = "PDF Document ($count pages)",
					chapters = chapters,
					source = LocalNovelSource,
				)
			}

			mangaRepository.storeManga(manga, replaceExisting = true)
			manga
		} catch (e: CancellationException) {
			throw e
		} catch (e: Exception) {
			e.printStackTraceDebug()
			null
		}
	}

	private fun queryDisplayName(uri: Uri): String? {
		return try {
			context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
				if (cursor.moveToFirst()) {
					val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
					if (idx != -1) cursor.getString(idx) else null
				} else null
			}
		} catch (e: Exception) {
			null
		}
	}

	companion object {
		fun isSupportedFile(file: File): Boolean {
			return file.extension.equals("epub", ignoreCase = true) ||
				file.extension.equals("pdf", ignoreCase = true)
		}
	}
}
