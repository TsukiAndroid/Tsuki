package io.github.landwarderer.futon.novel.ui.reader

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.landwarderer.futon.core.model.parcelable.ParcelableManga
import io.github.landwarderer.futon.core.nav.AppRouter
import io.github.landwarderer.futon.core.parser.MangaDataRepository
import io.github.landwarderer.futon.core.db.MangaDatabase
import io.github.landwarderer.futon.core.model.LocalNovelSource
import io.github.landwarderer.futon.core.model.isNsfw
import io.github.landwarderer.futon.core.model.moonlogContentType
import io.github.landwarderer.futon.moonlog.data.ReadingEventEntity
import io.github.landwarderer.futon.moonlog.data.ReadingSessionEntity
import io.github.landwarderer.futon.core.prefs.AppSettings
import io.github.landwarderer.futon.core.ui.BaseViewModel
import io.github.landwarderer.futon.core.util.ext.MutableEventFlow
import io.github.landwarderer.futon.core.util.ext.call
import io.github.landwarderer.futon.core.util.ext.printStackTraceDebug
import io.github.landwarderer.futon.history.data.HistoryRepository
import io.github.landwarderer.futon.history.domain.HistoryUpdateUseCase
import io.github.landwarderer.futon.novel.data.NovelStorageManager
import io.github.landwarderer.futon.novel.data.epub.EpubParser
import io.github.landwarderer.futon.novel.data.pdf.PdfRendererHelper
import io.github.landwarderer.futon.core.nav.ReaderIntent
import io.github.landwarderer.futon.reader.ui.ReaderState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaChapter
import javax.inject.Inject

@HiltViewModel
class NovelReaderViewModel @Inject constructor(
	private val savedStateHandle: SavedStateHandle,
	private val mangaDataRepository: MangaDataRepository,
	private val database: MangaDatabase,
	private val mangaRepositoryFactory: io.github.landwarderer.futon.core.parser.MangaRepository.Factory,
	private val historyRepository: HistoryRepository,
	private val historyUpdateUseCase: HistoryUpdateUseCase,
	private val novelStorageManager: NovelStorageManager,
	val settings: AppSettings,
) : BaseViewModel() {

	private val initialManga: Manga? = savedStateHandle.get<ParcelableManga>(AppRouter.KEY_MANGA)?.manga
	private val mangaId: Long = savedStateHandle.get<Long>(AppRouter.KEY_ID) ?: initialManga?.id ?: 0L
	private val initialState: ReaderState? = savedStateHandle.get<ReaderState>(ReaderIntent.EXTRA_STATE)
	private val isIncognito = savedStateHandle.get<Boolean>(ReaderIntent.EXTRA_INCOGNITO) == true

	private val _manga = MutableStateFlow<Manga?>(initialManga)
	val manga: StateFlow<Manga?> = _manga.asStateFlow()

	private val _chapters = MutableStateFlow<List<MangaChapter>>(emptyList())
	val chapters: StateFlow<List<MangaChapter>> = _chapters.asStateFlow()

	private val _currentChapterIndex = MutableStateFlow(0)
	val currentChapterIndex: StateFlow<Int> = _currentChapterIndex.asStateFlow()

	private val _currentChapter = MutableStateFlow<MangaChapter?>(null)
	val currentChapter: StateFlow<MangaChapter?> = _currentChapter.asStateFlow()

	private val _chapterContent = MutableStateFlow<String?>(null)
	val chapterContent: StateFlow<String?> = _chapterContent.asStateFlow()

	private val _isReadingLoading = MutableStateFlow(false)
	val isReadingLoading: StateFlow<Boolean> = _isReadingLoading.asStateFlow()

	private val _scrollProgress = MutableStateFlow(0f)
	val scrollProgress: StateFlow<Float> = _scrollProgress.asStateFlow()

	private val _isPdf = MutableStateFlow(false)
	val isPdf: StateFlow<Boolean> = _isPdf.asStateFlow()

	val onChapterAppended = MutableEventFlow<Triple<Int, String, String>>() // chapter index, title, html

	private var epubParser: EpubParser? = null
	private var pdfHelper: PdfRendererHelper? = null

	// Downloaded EPUB of an *online* novel: chapters present in it are read offline.
	private var offlineParser: EpubParser? = null
	private var offlineHrefById: Map<Long, String> = emptyMap()

	private var moonlogStartedAt: Long? = null
	private var moonlogCompleted = 0
	private val moonlogChapterIds = mutableSetOf<Long>()

	init {
		loadNovel()
	}

	override fun onCleared() {
		super.onCleared()
		pdfHelper?.close()
		pdfHelper = null
	}

	fun loadNovel() {
		launchJob(Dispatchers.IO) {
			_isReadingLoading.value = true
			try {
				var current = _manga.value
				if (current == null && mangaId != 0L) {
					current = mangaDataRepository.findMangaById(mangaId, withChapters = true)
					_manga.value = current
				}

				if (current == null) {
					_isReadingLoading.value = false
					return@launchJob
				}

				// Decode the URL properly: Uri.fromFile() percent-encodes spaces and the old
				// removePrefix("file://") never found files like "Novel Chapters.epub".
				val mangaFile = NovelStorageManager.fileFromUrl(current.url)

				val isPdfFile = mangaFile.exists() && mangaFile.extension.equals("pdf", ignoreCase = true)
				val isEpubFile = mangaFile.exists() && mangaFile.extension.equals("epub", ignoreCase = true)
				_isPdf.value = isPdfFile

				val chapterList = if (isEpubFile) {
					epubParser = EpubParser(mangaFile)
					val book = epubParser?.parseBook()
					book?.chapters?.map { ec ->
						MangaChapter(
							id = ec.id,
							title = ec.title,
							number = ec.index.toFloat(),
							volume = 0,
							url = ec.href,
							uploadDate = 0L,
							source = current.source,
							scanlator = null,
							branch = null,
						)
					} ?: emptyList()
				} else if (isPdfFile) {
					pdfHelper = PdfRendererHelper(mangaFile)
					val count = pdfHelper?.pageCount ?: 0
					(0 until count).map { pageIdx ->
						MangaChapter(
							id = pageIdx.toLong(),
							title = "Page ${pageIdx + 1}",
							number = (pageIdx + 1).toFloat(),
							volume = 0,
							url = "pdf://page/$pageIdx",
							uploadDate = 0L,
							source = current.source,
							scanlator = null,
							branch = null,
						)
					}
				} else {
					// Online novel: use the downloaded EPUB (if any) for chapters saved offline.
					var offlineChapters: List<MangaChapter> = emptyList()
					if (current.source != LocalNovelSource) {
						novelStorageManager.findDownloadedEpub(current)?.let { downloaded ->
							val parser = EpubParser(downloaded)
							val book = parser.parseBook()
							if (book != null && book.chapters.isNotEmpty()) {
								offlineParser = parser
								offlineHrefById = book.chapters.associate { it.id to it.href }
								offlineChapters = book.chapters.map { ec ->
									MangaChapter(
										id = ec.id,
										title = ec.title,
										number = ec.index.toFloat(),
										volume = 0,
										url = ec.href,
										uploadDate = 0L,
										source = current.source,
										scanlator = null,
										branch = null,
									)
								}
							}
						}
					}
					val repo = mangaRepositoryFactory.create(current.source)
					val remoteChapters = try {
						repo.getDetails(current).chapters.orEmpty()
					} catch (e: CancellationException) {
						throw e
					} catch (e: Exception) {
						// Offline: fall back to whatever was downloaded.
						if (offlineChapters.isEmpty()) throw e
						emptyList()
					}
					remoteChapters.ifEmpty { offlineChapters }
				}

				_chapters.value = chapterList

				// Restore both the chapter and the position within that chapter.
				val lastHistory = historyRepository.getOne(current)
				val targetChapterId = initialState?.chapterId ?: lastHistory?.chapterId
				val historyChapterIndex = lastHistory?.let { history ->
					chapterList.indexOfFirst { it.id == history.chapterId }
						.takeIf { it >= 0 }
						?: history.page.takeIf { it in chapterList.indices }
				}
				val startIdx = when {
					targetChapterId != null -> chapterList.indexOfFirst { it.id == targetChapterId }
						.takeIf { it >= 0 } ?: historyChapterIndex ?: 0
					historyChapterIndex != null -> historyChapterIndex
					else -> 0
				}.coerceIn(0, (chapterList.size - 1).coerceAtLeast(0))
				val restoreScroll = when {
					initialState != null && initialState.chapterId == chapterList.getOrNull(startIdx)?.id ->
						(initialState.scroll / 100f).coerceIn(0f, 1f)
					lastHistory != null && lastHistory.chapterId == chapterList.getOrNull(startIdx)?.id ->
						(lastHistory.scroll / 100f).coerceIn(0f, 1f)
					else -> 0f
				}
				_scrollProgress.value = restoreScroll

				if (chapterList.isNotEmpty()) {
					loadChapterAtIndex(startIdx, restoreScroll)
				} else {
					_chapterContent.value = "<div style='padding: 32px; text-align: center;'><p>No chapters found for this novel.</p></div>"
				}
			} catch (e: Exception) {
				e.printStackTraceDebug()
				_chapterContent.value = "<div style='padding: 32px; text-align: center;'><p>Error loading novel details.</p></div>"
			} finally {
				_isReadingLoading.value = false
			}
		}
	}

	fun loadChapterAtIndex(index: Int, restoreScroll: Float = 0f) {
		val list = _chapters.value
		if (index !in list.indices) return
		val target = list[index]
		_currentChapterIndex.value = index
		_currentChapter.value = target
		_scrollProgress.value = restoreScroll.coerceIn(0f, 1f)

		launchJob(Dispatchers.IO) {
			_isReadingLoading.value = true
			try {
				val content = fetchChapterHtml(target)
				if (content.isNullOrBlank()) {
					_chapterContent.value = "<div style='padding: 32px; text-align: center;'><p>Unable to load chapter content.</p><p style='opacity: 0.7; font-size: 0.9em;'>Please check your network connection and try again.</p></div>"
				} else {
					_chapterContent.value = content
				}
				saveReadingProgress(_scrollProgress.value)
			} catch (e: Exception) {
				e.printStackTraceDebug()
				_chapterContent.value = "<div style='padding: 32px; text-align: center;'><p>Error loading chapter.</p></div>"
			} finally {
				_isReadingLoading.value = false
			}
		}
	}

	fun switchChapter(delta: Int) {
		val nextIdx = _currentChapterIndex.value + delta
		loadChapterAtIndex(nextIdx)
	}

	fun loadNextChapterForInfiniteScroll() {
		recordMoonlogProgress(1f)
		val list = _chapters.value
		val nextIdx = _currentChapterIndex.value + 1
		if (nextIdx !in list.indices) return
		val nextChapter = list[nextIdx]
		saveReadingProgress(1f)

		launchJob(Dispatchers.IO) {
			try {
				val html = fetchChapterHtml(nextChapter)
				if (!html.isNullOrBlank()) {
					onChapterAppended.call(Triple(nextIdx, nextChapter.title.orEmpty(), html))
				}
			} catch (e: Exception) {
				e.printStackTraceDebug()
			}
		}
	}

	private suspend fun fetchChapterHtml(chapter: MangaChapter): String? = withContext(Dispatchers.IO) {
		val parser = epubParser
		if (parser != null) {
			return@withContext parser.getChapterHtml(chapter.url)
		}

		// Online novel whose chapter was downloaded: read it from the local EPUB first.
		val offlineHref = offlineHrefById[chapter.id]
		if (offlineHref != null) {
			val offlineHtml = offlineParser?.getChapterHtml(offlineHref)
			if (!offlineHtml.isNullOrBlank()) {
				return@withContext offlineHtml
			}
		}

		val curManga = _manga.value ?: return@withContext null
		try {
			// Online novel source: fetch pages / chapter content
			val repo = mangaRepositoryFactory.create(curManga.source)
			val pages = repo.getPages(chapter)
			// For text sources, pages may contain formatted text in url or html content
			val textBuilder = StringBuilder()
			for (page in pages) {
				val trimmed = page.url.trim()
				if (trimmed.startsWith("<p") || trimmed.startsWith("<div") || trimmed.startsWith("<html") || trimmed.startsWith("<span") || trimmed.startsWith("<article")) {
					textBuilder.append(trimmed)
				} else if (trimmed.isNotEmpty()) {
					textBuilder.append("<p>${trimmed}</p>")
				}
			}
			textBuilder.toString()
		} catch (e: Exception) {
			e.printStackTraceDebug()
			null
		}
	}

	fun updateScrollProgress(percent: Float) {
		updateChapterProgress(_currentChapterIndex.value, percent)
	}

	fun updateChapterProgress(chapterIndex: Int, percent: Float) {
		val chapter = _chapters.value.getOrNull(chapterIndex) ?: return
		val safePercent = percent.coerceIn(0f, 1f)
		_currentChapterIndex.value = chapterIndex
		_currentChapter.value = chapter
		_scrollProgress.value = safePercent
		savedStateHandle[ReaderIntent.EXTRA_STATE] = ReaderState(
			chapterId = chapter.id,
			page = chapterIndex,
			scroll = (safePercent * 100f).toInt(),
		)
		saveReadingProgress(safePercent)
		recordMoonlogProgress(safePercent)
	}

	/**
	 * Flush the last reader position when the Activity is backgrounded or closed.
	 * The WebView asks the bridge for one final scroll sample before this is called.
	 */
	fun saveCurrentProgress() {
		saveReadingProgress(_scrollProgress.value)
	}

	private fun recordMoonlogProgress(percent: Float) {
		val current = _manga.value ?: return
		val chapter = _currentChapter.value ?: return
		if (!settings.isStatsEnabled || isIncognito || settings.isIncognitoModeEnabled(current.isNsfw())) return
		if (moonlogStartedAt == null) moonlogStartedAt = System.currentTimeMillis()
		if (percent < 0.98f || !moonlogChapterIds.add(chapter.id)) return
		moonlogCompleted++
		val now = System.currentTimeMillis()
		CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
			database.getMoonlogDao().insertCompletedChapter(
				ReadingEventEntity(
					mangaId = current.id,
					chapterId = chapter.id,
					occurredAt = now,
					seriesTitle = current.title,
					sourceTitle = current.source.name,
					isNsfw = current.isNsfw(),
					contentType = current.moonlogContentType,
					chapterNumber = chapter.number,
					genreTags = current.tags.joinToString(separator = "\u001F") { it.title },
					seriesState = current.state?.name ?: "UNKNOWN",
				),
			)
		}
	}

	fun finishMoonlogSession() {
		val current = _manga.value ?: return
		val startedAt = moonlogStartedAt ?: return
		moonlogStartedAt = null
		if (!settings.isStatsEnabled || settings.isIncognitoModeEnabled(current.isNsfw())) return
		val endedAt = System.currentTimeMillis()
		CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
			database.getMoonlogDao().insertSession(
				ReadingSessionEntity(
					mangaId = current.id,
					startedAt = startedAt,
					endedAt = endedAt,
					durationMs = (endedAt - startedAt).coerceAtLeast(0L),
					pagesRead = 0,
					chaptersCompleted = moonlogCompleted,
					seriesTitle = current.title,
					sourceTitle = current.source.name,
					isNsfw = current.isNsfw(),
					contentType = current.moonlogContentType,
				),
			)
		}
	}

	private fun saveReadingProgress(percent: Float) {
		val cur = _manga.value ?: return
		val chap = _currentChapter.value ?: return
		val chaps = _chapters.value
		val chapterIndex = _currentChapterIndex.value.coerceIn(0, (chaps.size - 1).coerceAtLeast(0))
		val chapterProgress = percent.coerceIn(0f, 1f)
		val currentBranch = chap.branch
		val branchChapters = chaps.filter { it.branch == currentBranch }
		val branchIndex = branchChapters.indexOfFirst { it.id == chap.id }.coerceAtLeast(0)
		val seriesProgress = if (branchChapters.isEmpty()) {
			chapterProgress
		} else {
			((branchIndex + chapterProgress) / branchChapters.size.toFloat()).coerceIn(0f, 1f)
		}
		val readerState = ReaderState(
			chapterId = chap.id,
			page = chapterIndex,
			scroll = (chapterProgress * 100f).toInt(),
		)
		savedStateHandle[ReaderIntent.EXTRA_STATE] = readerState
		historyUpdateUseCase.invokeAsync(
			manga = cur.copy(chapters = chaps),
			readerState = readerState,
			percent = seriesProgress,
		)
	}

	fun getPdfHelper(): PdfRendererHelper? = pdfHelper

	fun getEpubParser(): EpubParser? = epubParser
}
