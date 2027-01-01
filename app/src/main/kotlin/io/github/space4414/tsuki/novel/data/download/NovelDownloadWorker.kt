package io.github.space4414.tsuki.novel.data.download

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.await
import dagger.Reusable
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.space4414.tsuki.core.parser.MangaDataRepository
import io.github.space4414.tsuki.core.parser.MangaRepository
import io.github.space4414.tsuki.core.util.ext.getDisplayMessage
import io.github.space4414.tsuki.core.util.ext.printStackTraceDebug
import io.github.space4414.tsuki.download.domain.DownloadState
import io.github.space4414.tsuki.download.ui.worker.DownloadNotificationFactory
import io.github.space4414.tsuki.download.ui.worker.DownloadTask
import io.github.space4414.tsuki.download.ui.worker.PausingHandle
import io.github.space4414.tsuki.download.ui.worker.PausingReceiver
import io.github.space4414.tsuki.local.data.LocalStorageChanges
import io.github.space4414.tsuki.local.domain.model.LocalManga
import io.github.space4414.tsuki.novel.data.NovelStorageManager
import io.github.space4414.tsuki.novel.data.epub.EpubParser
import io.github.space4414.tsuki.novel.data.epub.NovelEpubWriter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import org.koitharu.kotatsu.parsers.model.MangaListFilter
import org.koitharu.kotatsu.parsers.model.SortOrder
import org.koitharu.kotatsu.parsers.exception.TooManyRequestExceptions
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltWorker
class NovelDownloadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val mangaDataRepository: MangaDataRepository,
    private val mangaRepositoryFactory: MangaRepository.Factory,
    private val novelStorageManager: NovelStorageManager,
    @LocalStorageChanges private val localStorageChanges: MutableSharedFlow<LocalManga?>,
    notificationFactoryFactory: DownloadNotificationFactory.Factory,
) : CoroutineWorker(appContext, params) {

    private val task = DownloadTask(params.inputData)
    private val notificationFactory = notificationFactoryFactory.create(params.id, task.isSilent)
    private val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Volatile
    private var lastState: DownloadState? = null

    override suspend fun doWork(): Result {
        setForeground(getForegroundInfo())
        return try {
            val manga = mangaDataRepository.findMangaById(task.mangaId, withChapters = true)
                ?: error("Novel could not be found in the library cache")
            val initialState = DownloadState(manga = manga, isIndeterminate = true)
            lastState = initialState
            publish(initialState)

            val pauseHandle = PausingHandle()
            if (task.isPaused) pauseHandle.pause()
            withContext(pauseHandle) {
                downloadNovel(manga)
            }
            Result.success(checkNotNull(lastState).toWorkData())
        } catch (error: CancellationException) {
            withContext(NonCancellable) {
                lastState?.let { state ->
                    notificationManager.notify(id.hashCode(), notificationFactory.create(state.copy(isStopped = true)))
                }
            }
            throw error
        } catch (error: Exception) {
            error.printStackTraceDebug("NovelDownloadWorker")
            if (shouldRetryNovelDownload(error, runAttemptCount)) {
                return Result.retry()
            }
            val manga = mangaDataRepository.findMangaById(task.mangaId, withChapters = true)
            if (manga != null) {
                val failed = DownloadState(
                    manga = manga,
                    isIndeterminate = false,
                    error = error,
                    errorMessage = error.getDisplayMessage(applicationContext.resources),
                )
                lastState = failed
                publish(failed)
                Result.failure(failed.toWorkData())
            } else {
                Result.failure()
            }
        } finally {
            notificationManager.cancel(id.hashCode())
        }
    }

    override suspend fun getForegroundInfo(): ForegroundInfo {
        val notification = notificationFactory.create(lastState)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(id.hashCode(), notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(id.hashCode(), notification)
        }
    }

    private suspend fun downloadNovel(manga: org.koitharu.kotatsu.parsers.model.Manga) {
        val receiver = PausingReceiver(id, PausingHandle.current())
        ContextCompat.registerReceiver(
            applicationContext,
            receiver,
            PausingReceiver.createIntentFilter(id),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        try {
            val repository = mangaRepositoryFactory.create(manga.source)
            // Never trust the Manga/Chapter objects restored from the download queue as the
            // source of network addresses. A previous reader page payload can be persisted in
            // the wrong URL field; asking the source listing for this title gives us fresh,
            // canonical manga and chapter URLs before any page request is made.
            (repository as? io.github.space4414.tsuki.core.parser.CachingMangaRepository)
                ?.invalidateCache()
            val sourceMatches = repository.getList(
                0,
                SortOrder.RELEVANCE,
                MangaListFilter(query = manga.title),
            )
            val canonicalManga = sourceMatches.firstOrNull {
                it.title.trim().equals(manga.title.trim(), ignoreCase = true) && it.url.isHttpUrl()
            } ?: sourceMatches.firstOrNull {
                it.url.isHttpUrl() && it.publicUrl == manga.publicUrl
            } ?: error("Could not find a fresh source entry for \"${manga.title}\". Open the novel from its source and try again.")

            val selectedIds = task.chaptersIds?.toSet()
            val selectedTitles = manga.chapters.orEmpty()
                .filter { selectedIds == null || it.id in selectedIds }
                .mapNotNull { it.title?.trim()?.takeIf(String::isNotEmpty) }
                .toSet()
            val details = repository.getDetails(canonicalManga)
            val allChapters = details.chapters.orEmpty()
            val chapters = if (selectedIds == null) {
                allChapters
            } else {
                allChapters.filter { chapter ->
                    chapter.id in selectedIds ||
                        chapter.title?.trim()?.let(selectedTitles::contains) == true
                }
            }
            check(chapters.isNotEmpty()) { "No chapters were selected for download" }
            if (selectedIds != null) {
                check(chapters.size >= selectedTitles.size) {
                    "Some selected chapters are no longer available at the source"
                }
            }

            mangaDataRepository.storeManga(details, replaceExisting = true)
            val indexedManga = details.copy(id = manga.id)
            val outputDirectory = novelStorageManager.getDownloadDirectory(indexedManga)
            val outputFile = File(outputDirectory, "Novel Chapters.epub")
            // Carry forward partial EPUBs created by earlier builds, which were stored
            // directly under novels/ instead of inside a per-novel directory.
            if (!outputFile.exists()) {
                val legacyFile = novelStorageManager.novelsDir.listFiles().orEmpty()
                    .firstOrNull {
                        it.isFile && it.extension.equals("epub", ignoreCase = true) &&
                            it.name.endsWith("_${details.id}.epub", ignoreCase = true)
                    }
                legacyFile?.copyTo(outputFile, overwrite = false)
            }

            val chapterContent = ArrayList<Pair<org.koitharu.kotatsu.parsers.model.MangaChapter, String>>(chapters.size)
            var completedChapters = 0
            for ((index, chapter) in chapters.withIndex()) {
                checkIsPaused()
                check(
                    chapter.url.startsWith("https://", ignoreCase = true) ||
                        chapter.url.startsWith("http://", ignoreCase = true),
                ) {
                    "The source returned an invalid chapter URL for ${chapter.title}. Refresh the novel details and try again."
                }
                publish(
                    DownloadState(
                        manga = details,
                        isIndeterminate = true,
                        totalChapters = chapters.size,
                        currentChapter = index,
                        downloadedChapters = completedChapters,
                    ),
                )
                val pages = runFailsafe { repository.getPages(chapter) } ?: continue
                val html = pages.joinToString("\n") { page ->
                    page.url.takeIf { it.isNotBlank() }
                        ?: error("The source returned an empty chapter")
                }
                check(html.isNotBlank()) { "Chapter content is empty: ${chapter.title}" }
                chapterContent += chapter to html
                completedChapters++

                publish(
                    DownloadState(
                        manga = details,
                        isIndeterminate = false,
                        totalChapters = chapters.size,
                        currentChapter = index,
                        totalPages = 1,
                        currentPage = 0,
                        downloadedChapters = completedChapters,
                    ),
                )
            }

            checkIsPaused()
            // Preserve chapters from an earlier partial download when adding more chapters later.
            val newlyDownloaded = chapterContent.associate { it.first.id to it.second }
            val existingByTitle = if (outputFile.exists()) {
                val parser = EpubParser(outputFile)
                parser.parseBook()?.chapters.orEmpty().mapNotNull { savedChapter ->
                    parser.getChapterHtml(savedChapter.href)?.let { html ->
                        savedChapter.title.trim().lowercase() to html
                    }
                }.toMap()
            } else {
                emptyMap()
            }
            val mergedContent = details.chapters.orEmpty().mapNotNull { chapter ->
                val html = newlyDownloaded[chapter.id]
                    ?: existingByTitle[chapter.title.orEmpty().trim().lowercase()]
                html?.let { chapter to it }
            }
            check(mergedContent.isNotEmpty()) { "No chapter content was available to package" }
            val completedFile = NovelEpubWriter.create(outputFile, details, mergedContent)
            // Persist the same rich manga/chapter metadata used by local manga downloads.
            novelStorageManager.writeDownloadIndex(outputDirectory, indexedManga, mergedContent.map { it.first })
            val localNovel = novelStorageManager.importNovel(Uri.fromFile(completedFile))
                ?: error("The EPUB was created but Tsuki could not add it to Local Novels")
            val localManga = LocalManga(localNovel)
            localStorageChanges.emit(localManga)

            val completeState = DownloadState(
                manga = details,
                isIndeterminate = false,
                totalChapters = chapters.size,
                currentChapter = chapters.size.coerceAtLeast(1) - 1,
                totalPages = 1,
                currentPage = 0,
                downloadedChapters = completedChapters,
                localManga = localManga,
            )
            publish(completeState)
        } finally {
            withContext(NonCancellable) {
                applicationContext.unregisterReceiver(receiver)
            }
        }
    }

    private fun String.isHttpUrl(): Boolean {
        return startsWith("https://", ignoreCase = true) ||
            startsWith("http://", ignoreCase = true)
    }

    private suspend fun checkIsPaused() {
        val pauseHandle = PausingHandle.current()
        if (!pauseHandle.isPaused) return
        val previous = checkNotNull(lastState)
        publish(previous.copy(isPaused = true))
        try {
            pauseHandle.awaitResumed()
        } finally {
            publish(previous.copy(isPaused = false))
        }
    }

    private suspend fun <T> runFailsafe(block: suspend () -> T): T? {
        var attemptsLeft = 2
        while (true) {
            checkIsPaused()
            try {
                return block()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (attemptsLeft > 0) {
                    attemptsLeft--
                    delay(2_000L)
                    continue
                }
                val pauseHandle = PausingHandle.current()
                if (pauseHandle.skipAllErrors()) return null
                val previous = checkNotNull(lastState)
                publish(
                    previous.copy(
                        isPaused = true,
                        error = error,
                        errorMessage = error.getDisplayMessage(applicationContext.resources),
                    ),
                )
                pauseHandle.pause()
                try {
                    pauseHandle.awaitResumed()
                    if (pauseHandle.skipCurrentError()) return null
                } finally {
                    publish(previous.copy(isPaused = false, error = null, errorMessage = null))
                }
                attemptsLeft = 2
            }
        }
    }

    private suspend fun publish(state: DownloadState) {
        lastState = state
        notificationManager.notify(id.hashCode(), notificationFactory.create(state))
        setProgress(state.toWorkData())
    }

    @Reusable
    class Scheduler @Inject constructor(
        private val mangaDataRepository: MangaDataRepository,
        private val workManager: WorkManager,
    ) {
        suspend fun schedule(tasks: Collection<Pair<org.koitharu.kotatsu.parsers.model.Manga, DownloadTask>>) {
            if (tasks.isEmpty()) return
            val requests = tasks.map { (manga, task) ->
                mangaDataRepository.storeManga(manga, replaceExisting = true)
                OneTimeWorkRequestBuilder<NovelDownloadWorker>()
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiredNetworkType(
                                if (task.allowMeteredNetwork) NetworkType.CONNECTED else NetworkType.UNMETERED,
                            )
                            .build(),
                    )
                    .addTag("download")
                    .keepResultsForAtLeast(30, TimeUnit.DAYS)
                    .setBackoffCriteria(BackoffPolicy.LINEAR, 10, TimeUnit.SECONDS)
                    .setInputData(task.toData())
                    .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                    .build()
            }
            workManager.enqueue(requests).await()
        }
    }
}


internal fun shouldRetryNovelDownload(error: Exception, runAttemptCount: Int): Boolean {
    return runAttemptCount < MAX_NOVEL_DOWNLOAD_RETRIES &&
        (error is java.io.IOException || error is TooManyRequestExceptions)
}

private const val MAX_NOVEL_DOWNLOAD_RETRIES = 3
