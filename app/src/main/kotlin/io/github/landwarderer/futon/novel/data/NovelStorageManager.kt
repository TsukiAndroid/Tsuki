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
import io.github.landwarderer.futon.local.data.MangaIndex
import io.github.landwarderer.futon.local.domain.model.LocalManga
import io.github.landwarderer.futon.novel.data.epub.EpubParser
import io.github.landwarderer.futon.novel.data.pdf.PdfRendererHelper
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaChapter
import org.koitharu.kotatsu.parsers.model.MangaTag
import org.koitharu.kotatsu.parsers.util.longHashCode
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
				// Downloaded novels live one folder per book; continue accepting older
				// standalone EPUB/PDF files directly inside the selected directory.
				val files = dir.walkTopDown().filter { file ->
					!file.isHidden && !file.name.startsWith(".") &&
						file.isFile && file.isReadable() && isSupportedFile(file)
				}.toList()
				for (file in files) {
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

	/**
	 * Novels downloaded by Tsuki (one folder per novel with an index.json and an EPUB).
	 * These are shown in the main "Local storage" list next to downloaded manga.
	 */
	suspend fun getDownloadedNovels(): List<LocalManga> = withContext(Dispatchers.IO) {
		val result = ArrayList<LocalManga>()
		val seenPaths = HashSet<String>()
		for (directory in getNovelDirectories()) {
			try {
				if (!directory.isDirectory || !directory.isReadable()) continue
				val indexFiles = directory.walkTopDown()
					.maxDepth(3)
					.filter { it.isFile && it.name.equals("index.json", ignoreCase = true) }
					.toList()
				for (indexFile in indexFiles) {
					val epub = indexFile.parentFile?.listFiles().orEmpty().firstOrNull {
						it.isFile && !it.isHidden && it.extension.equals("epub", ignoreCase = true)
					} ?: continue
					if (!seenPaths.add(epub.absolutePath)) continue
					val novel = parseFileToManga(epub) ?: continue
					result.add(LocalManga(novel, epub))
				}
			} catch (e: CancellationException) {
				throw e
			} catch (e: Throwable) {
				e.printStackTraceDebug("NovelStorageManager::getDownloadedNovels")
			}
		}
		result
	}

	/** Re-reads a local novel from disk: metadata, cover and only the downloaded chapters. */
	suspend fun getLocalNovelDetails(manga: Manga): Manga? = withContext(Dispatchers.IO) {
		val file = fileFromUrl(manga.url)
		if (!file.exists() || !file.isReadable()) return@withContext null
		parseFileToManga(file)
	}

	/** Deletes a downloaded novel together with its index and cover. */
	suspend fun deleteDownloadedNovel(manga: Manga): Boolean = withContext(Dispatchers.IO) {
		val file = fileFromUrl(manga.url)
		val folder = file.parentFile
		if (folder != null && File(folder, "index.json").isFile) {
			// Only remove files that belong to a Tsuki novel download.
			folder.listFiles().orEmpty().filter {
				it.isFile && (
					it.extension.equals("epub", ignoreCase = true) ||
						it.name.startsWith("index.json") ||
						it.name.endsWith(".epub.index.json", ignoreCase = true) ||
						it.nameWithoutExtension.equals("cover", ignoreCase = true)
					)
			}.forEach { it.delete() }
			folder.delete() // succeeds only when the folder is empty now
			!file.exists()
		} else {
			file.delete()
		}
	}

	/** Returns the stable per-novel folder, avoiding collisions between same-title books. */
	fun getDownloadDirectory(manga: Manga): File {
		val safeName = manga.title
			.map { character ->
				if (character == '/' || character == '\\' || character == ':' || character == '*' ||
					character == '?' || character == '"' || character == '<' || character == '>' || character == '|'
				) '_' else character
			}
			.joinToString("")
			.trim()
			.take(80)
			.ifBlank { "Novel" }
		var directory = File(novelsDir, safeName)
		val existingIndex = directory.takeIf { it.isDirectory }
			?.let { MangaIndex.read(File(it, "index.json"))?.getMangaInfo() }
		if (directory.exists() && existingIndex != null && existingIndex.id != manga.id) {
			directory = File(novelsDir, "${safeName}_${manga.id}")
		}
		check(directory.exists() || directory.mkdirs()) { "Unable to create novel download folder" }
		return directory
	}

	/** Writes the same manga/chapter metadata format used by local manga downloads. */
	fun writeDownloadIndex(directory: File, manga: Manga, chapters: List<MangaChapter>) {
		val index = MangaIndex(null)
		index.setMangaInfo(manga.copy(chapters = emptyList()))
		chapters.forEachIndexed { position, chapter ->
			index.addChapter(IndexedValue(position, chapter), null)
		}
		val destination = File(directory, "index.json")
		val temporary = File(directory, "index.json.tmp")
		temporary.writeText(index.toString())
		check(temporary.renameTo(destination) || (destination.delete() && temporary.renameTo(destination))) {
			"Unable to save novel download index"
		}
	}

	/** Returns downloaded source chapter IDs from each novel's local manga-style index. */
	suspend fun getDownloadedChapterIds(manga: Manga): Set<Long> = withContext(Dispatchers.IO) {
		val result = HashSet<Long>()
		for (directory in getNovelDirectories()) {
			if (!directory.isDirectory || !directory.isReadable()) continue
			val indexFiles = directory.walkTopDown()
				.filter { it.isFile && it.name.equals("index.json", ignoreCase = true) }
				.toList()
			for (indexFile in indexFiles) {
				val indexedManga = MangaIndex.read(indexFile)?.getMangaInfo() ?: continue
				if (indexedManga.id == manga.id ||
					(manga.publicUrl.isNotBlank() && indexedManga.publicUrl == manga.publicUrl)
				) {
					indexedManga.chapters.orEmpty().mapTo(result) { it.id }
				}
			}
			// Compatibility with EPUBs produced by earlier PR #57 builds.
			val legacyIndexes = directory.listFiles().orEmpty()
				.filter { it.isFile && it.name.endsWith(".epub.index.json", ignoreCase = true) }
			for (legacyIndex in legacyIndexes) {
				try {
					val manifest = JSONObject(legacyIndex.readText())
					val matches = manifest.optLong("sourceMangaId", Long.MIN_VALUE) == manga.id ||
						manifest.optLong("canonicalMangaId", Long.MIN_VALUE) == manga.id ||
						(manga.publicUrl.isNotBlank() && manifest.optString("sourceUrl") == manga.publicUrl)
					if (!matches) continue
					val chapters = manifest.optJSONArray("chapters") ?: continue
					for (i in 0 until chapters.length()) {
						val chapter = chapters.optJSONObject(i) ?: continue
						if (chapter.has("sourceChapterId")) result.add(chapter.getLong("sourceChapterId"))
						if (chapter.has("canonicalChapterId")) result.add(chapter.getLong("canonicalChapterId"))
					}
				} catch (e: Exception) {
					e.printStackTraceDebug("NovelStorageManager::legacyIndex")
				}
			}
		}
		result
	}

	/**
	 * Finds the downloaded EPUB that belongs to an online novel, matching it through the
	 * per-novel index.json written by the download worker (source manga ID or public URL).
	 */
	suspend fun findDownloadedEpub(manga: Manga): File? = withContext(Dispatchers.IO) {
		for (directory in getNovelDirectories()) {
			if (!directory.isDirectory || !directory.isReadable()) continue
			val indexFiles = directory.walkTopDown()
				.filter { it.isFile && it.name.equals("index.json", ignoreCase = true) }
				.toList()
			for (indexFile in indexFiles) {
				val indexedManga = MangaIndex.read(indexFile)?.getMangaInfo() ?: continue
				val matches = indexedManga.id == manga.id ||
					(manga.publicUrl.isNotBlank() && indexedManga.publicUrl == manga.publicUrl)
				if (!matches) continue
				val epub = indexFile.parentFile?.listFiles().orEmpty().firstOrNull {
					it.isFile && !it.isHidden && it.extension.equals("epub", ignoreCase = true)
				}
				if (epub != null) return@withContext epub
			}
		}
		null
	}

	/**
	 * Returns the downloaded copy of an online novel. Its chapters keep the original source
	 * chapter IDs, so the details screen can match them against the online chapter list.
	 */
	suspend fun findSavedNovel(manga: Manga): Manga? {
		val epub = findDownloadedEpub(manga) ?: return null
		return parseFileToManga(epub)
	}

	private fun String?.normalizedNovelTitle(): String = this.orEmpty()
		.trim()
		.lowercase()
		.replace(Regex("\\s+"), " ")

	/** Cover saved next to the EPUB by the download worker (cover.jpg / cover.png / ...). */
	private fun findLocalCoverUri(directory: File?): String? {
		val cover = directory?.listFiles().orEmpty().firstOrNull {
			it.isFile && it.length() > 0 &&
				it.nameWithoutExtension.equals("cover", ignoreCase = true) &&
				it.extension.lowercase() in COVER_EXTENSIONS
		} ?: return null
		return Uri.fromFile(cover).toString()
	}

	private suspend fun parseFileToManga(file: File): Manga? {
		return try {
			val isEpub = file.extension.equals("epub", ignoreCase = true)
			val isPdf = file.extension.equals("pdf", ignoreCase = true)
			if (!isEpub && !isPdf) return null

			val title = file.nameWithoutExtension
			val mangaId = file.absolutePath.longHashCode()
			// Local novel URLs are consumed by URI-based storage and reader APIs.
			// Keep the file scheme instead of persisting a bare /storage/... path.
			// NOTE: Uri.fromFile() percent-encodes spaces ("Novel Chapters.epub" becomes
			// "Novel%20Chapters.epub"), so always decode with fileFromUrl() when reading it back.
			val fileUri = Uri.fromFile(file).toString()

			val manga = if (isEpub) {
				val epubParser = EpubParser(file)
				val book = epubParser.parseBook()
				val indexedManga = MangaIndex.read(File(file.parentFile, "index.json"))?.getMangaInfo()
				val indexedChapters = indexedManga?.chapters.orEmpty()
				val epubChapters = book?.chapters.orEmpty()
				val chapters = if (indexedChapters.isNotEmpty()) {
					indexedChapters.mapNotNull { savedChapter ->
						val epubChapter = epubChapters.firstOrNull { it.id == savedChapter.id }
							?: epubChapters.firstOrNull {
								it.title.normalizedNovelTitle() == savedChapter.title.normalizedNovelTitle()
							}
						epubChapter?.let {
							savedChapter.copy(url = it.href, source = LocalNovelSource)
						}
					}
				} else {
					epubChapters.map { ec ->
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
					}
				}

				if (indexedManga != null) {
					indexedManga.copy(
						id = mangaId,
						title = book?.title ?: indexedManga.title,
						url = fileUri,
						publicUrl = fileUri,
						// Prefer the cover saved on disk; fall back to the one stored in index.json.
						coverUrl = findLocalCoverUri(file.parentFile) ?: indexedManga.coverUrl,
						largeCoverUrl = null,
						chapters = chapters,
						source = LocalNovelSource,
					)
				} else {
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
				}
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
		private val COVER_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "avif")

		fun isSupportedFile(file: File): Boolean {
			return file.extension.equals("epub", ignoreCase = true) ||
				file.extension.equals("pdf", ignoreCase = true)
		}

		/**
		 * Turns a stored novel URL ("file:///...%20..." or a bare path) back into a real File.
		 * Plain removePrefix("file://") leaves %20 in the path and the file is never found.
		 */
		fun fileFromUrl(url: String): File {
			if (url.startsWith("file:", ignoreCase = true)) {
				Uri.parse(url).path?.let { return File(it) }
			}
			return File(url.removePrefix("file://"))
		}
	}
}
