package io.github.space4414.tsuki.backups.data

import androidx.collection.ArrayMap
import androidx.room.withTransaction
import dagger.Reusable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.collectIndexed
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.DecodeSequenceMode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeToSequence
import kotlinx.serialization.json.encodeToStream
import kotlinx.serialization.serializer
import org.json.JSONArray
import org.json.JSONObject
import io.github.space4414.tsuki.backups.data.model.BackupIndex
import io.github.space4414.tsuki.backups.data.model.BookmarkBackup
import io.github.space4414.tsuki.backups.data.model.CategoryBackup
import io.github.space4414.tsuki.backups.data.model.FavouriteBackup
import io.github.space4414.tsuki.backups.data.model.HistoryBackup
import io.github.space4414.tsuki.backups.data.model.MangaBackup
import io.github.space4414.tsuki.backups.data.model.ScrobblingBackup
import io.github.space4414.tsuki.backups.data.model.SourceBackup
import io.github.space4414.tsuki.backups.data.model.StatisticBackup
import io.github.space4414.tsuki.backups.domain.BackupSection
import io.github.space4414.tsuki.core.db.MangaDatabase
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.util.CompositeResult
import io.github.space4414.tsuki.core.util.progress.Progress
import io.github.space4414.tsuki.explore.data.MangaSourcesRepository
import io.github.space4414.tsuki.filter.data.PersistableFilter
import io.github.space4414.tsuki.filter.data.SavedFiltersRepository
import org.koitharu.kotatsu.parsers.util.runCatchingCancellable
import io.github.space4414.tsuki.reader.data.TapGridSettings
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject

@Reusable
class BackupRepository @Inject constructor(
    private val database: MangaDatabase,
    private val settings: AppSettings,
    private val tapGridSettings: TapGridSettings,
    private val mangaSourcesRepository: MangaSourcesRepository,
    private val savedFiltersRepository: SavedFiltersRepository,
) {

    private val json = Json {
        allowSpecialFloatingPointValues = true
        coerceInputValues = true
        encodeDefaults = true
        ignoreUnknownKeys = true
        useAlternativeNames = false
    }

    suspend fun createBackup(
        output: ZipOutputStream,
        progress: FlowCollector<Progress>?,
    ) {
        progress?.emit(Progress.INDETERMINATE)
        var commonProgress = Progress(0, BackupSection.entries.size)
        for (section in BackupSection.entries) {
            when (section) {
                BackupSection.INDEX -> output.writeJsonArray(
                    section = BackupSection.INDEX,
                    data = flowOf(BackupIndex()),
                    serializer = serializer(),
                )

                BackupSection.HISTORY -> output.writeJsonArray(
                    section = BackupSection.HISTORY,
                    data = database.getHistoryDao().dump().map { HistoryBackup(it) },
                    serializer = serializer(),
                )

                BackupSection.CATEGORIES -> output.writeJsonArray(
                    section = BackupSection.CATEGORIES,
                    data = database.getFavouriteCategoriesDao().findAll().asFlow().map { CategoryBackup(it) },
                    serializer = serializer(),
                )

                BackupSection.FAVOURITES -> output.writeJsonArray(
                    section = BackupSection.FAVOURITES,
                    data = database.getFavouritesDao().dump().map { FavouriteBackup(it) },
                    serializer = serializer(),
                )

                BackupSection.SETTINGS -> output.writeString(
                    section = BackupSection.SETTINGS,
                    data = dumpSettings(),
                )

                BackupSection.SETTINGS_READER_GRID -> output.writeString(
                    section = BackupSection.SETTINGS_READER_GRID,
                    data = dumpReaderGridSettings(),
                )

                BackupSection.BOOKMARKS -> output.writeJsonArray(
                    section = BackupSection.BOOKMARKS,
                    data = database.getBookmarksDao().dump().map { BookmarkBackup(it.first, it.second) },
                    serializer = serializer(),
                )

                BackupSection.SOURCES -> output.writeJsonArray(
                    section = BackupSection.SOURCES,
                    data = database.getSourcesDao().dumpEnabled().map { SourceBackup(it) },
                    serializer = serializer(),
                )

                BackupSection.SCROBBLING -> output.writeJsonArray(
                    section = BackupSection.SCROBBLING,
                    data = database.getScrobblingDao().dumpEnabled().map { ScrobblingBackup(it) },
                    serializer = serializer(),
                )

                BackupSection.STATS -> output.writeJsonArray(
                    section = BackupSection.STATS,
                    data = database.getStatsDao().dumpEnabled().map { StatisticBackup(it) },
                    serializer = serializer(),
                )

                BackupSection.SAVED_FILTERS -> {
                    val sources = mangaSourcesRepository.getEnabledSources()
                    val filters = sources.flatMap { source ->
                        savedFiltersRepository.getAll(source)
                    }
                    output.writeJsonArray(
                        section = BackupSection.SAVED_FILTERS,
                        data = filters.asFlow(),
                        serializer = serializer(),
                    )
                }
            }
            progress?.emit(commonProgress)
            commonProgress++
        }
        progress?.emit(commonProgress)
    }

    suspend fun restoreBackup(
        input: ZipInputStream,
        sections: Set<BackupSection>,
        progress: FlowCollector<Progress>?,
    ): CompositeResult {
        progress?.emit(Progress.INDETERMINATE)

        // Stage and decode every known entry before touching the database or preferences.
        // This prevents a truncated/corrupt later ZIP entry from leaving a half-restored app.
        val stagedEntries = stageAndValidateBackup(input)
        try {
            var commonProgress = Progress(0, sections.size)
            var result = CompositeResult.EMPTY
            for (staged in stagedEntries) {
                val section = BackupSection.of(ZipEntry(staged.name))
                if (section in sections) {
                    FileInputStream(staged.file).use { entryInput ->
                        result += when (section) {
                            BackupSection.INDEX -> CompositeResult.EMPTY
                            BackupSection.HISTORY -> {
                                val restored = entryInput.readJsonArray<HistoryBackup>(serializer()).restoreToDb {
                                    upsertManga(it.manga)
                                    getHistoryDao().upsert(it.toEntity())
                                }
                                database.getMoonlogDao().importLegacyHistoryProgress()
                                restored
                            }
                            BackupSection.CATEGORIES -> entryInput.readJsonArray<CategoryBackup>(serializer()).restoreToDb {
                                getFavouriteCategoriesDao().upsert(it.toEntity())
                            }
                            BackupSection.FAVOURITES -> entryInput.readJsonArray<FavouriteBackup>(serializer()).restoreToDb {
                                upsertManga(it.manga)
                                getFavouritesDao().upsert(it.toEntity())
                            }
                            BackupSection.SETTINGS -> entryInput.readMap().let { restored ->
                                settings.upsertAll(mergeRestoredSettings(restored, settings.getAllValues()))
                                CompositeResult.success()
                            }
                            BackupSection.SETTINGS_READER_GRID -> entryInput.readMap().let {
                                tapGridSettings.upsertAll(it)
                                CompositeResult.success()
                            }
                            BackupSection.BOOKMARKS -> entryInput.readJsonArray<BookmarkBackup>(serializer()).restoreToDb {
                                upsertManga(it.manga)
                                getBookmarksDao().upsert(it.bookmarks.map { b -> b.toEntity() })
                            }
                            BackupSection.SOURCES -> entryInput.readJsonArray<SourceBackup>(serializer()).restoreToDb {
                                getSourcesDao().upsert(it.toEntity())
                            }
                            BackupSection.SCROBBLING -> entryInput.readJsonArray<ScrobblingBackup>(serializer()).restoreToDb {
                                getScrobblingDao().upsert(it.toEntity())
                            }
                            BackupSection.STATS -> {
                                val restored = entryInput.readJsonArray<StatisticBackup>(serializer()).restoreToDb {
                                    getStatsDao().upsert(it.toEntity())
                                }
                                database.getMoonlogDao().importLegacyStats()
                                restored
                            }
                            BackupSection.SAVED_FILTERS -> entryInput.readJsonArray<PersistableFilter>(serializer())
                                .restoreWithoutTransaction { savedFiltersRepository.save(it) }
                            null -> CompositeResult.EMPTY
                        }
                    }
                    progress?.emit(commonProgress)
                    commonProgress++
                }
            }
            if (BackupSection.HISTORY in sections || BackupSection.STATS in sections) {
                database.getMoonlogDao().setMoonlogWelcomePending()
            }
            progress?.emit(commonProgress)
            return result
        } finally {
            stagedEntries.forEach { it.file.delete() }
        }
    }

    private data class StagedBackupEntry(val name: String, val file: File)

    private fun stageAndValidateBackup(input: ZipInputStream): List<StagedBackupEntry> {
        val staged = mutableListOf<StagedBackupEntry>()
        val seenEntries = mutableSetOf<String>()
        try {
            var entry = input.nextEntry
            while (entry != null) {
                validateBackupEntryName(entry.name, entry.isDirectory, seenEntries)
                val section = BackupSection.of(entry)
                if (section == null) {
                    input.closeEntry()
                } else {
                    val file = File.createTempFile("tsuki-restore-", ".entry")
                    staged += StagedBackupEntry(entry.name, file)
                    FileOutputStream(file).use { output -> input.copyTo(output) }
                    FileInputStream(file).use { content ->
                        when (section) {
                            BackupSection.INDEX -> content.readJsonArray<BackupIndex>(serializer()).forEach { }
                            BackupSection.HISTORY -> content.readJsonArray<HistoryBackup>(serializer()).forEach { }
                            BackupSection.CATEGORIES -> content.readJsonArray<CategoryBackup>(serializer()).forEach { }
                            BackupSection.FAVOURITES -> content.readJsonArray<FavouriteBackup>(serializer()).forEach { }
                            BackupSection.SETTINGS, BackupSection.SETTINGS_READER_GRID -> content.readMap()
                            BackupSection.BOOKMARKS -> content.readJsonArray<BookmarkBackup>(serializer()).forEach { }
                            BackupSection.SOURCES -> content.readJsonArray<SourceBackup>(serializer()).forEach { }
                            BackupSection.SCROBBLING -> content.readJsonArray<ScrobblingBackup>(serializer()).forEach { }
                            BackupSection.STATS -> content.readJsonArray<StatisticBackup>(serializer()).forEach { }
                            BackupSection.SAVED_FILTERS -> content.readJsonArray<PersistableFilter>(serializer()).forEach { }
                        }
                    }
                }
                entry = input.nextEntry
            }
            return staged
        } catch (error: Throwable) {
            staged.forEach { it.file.delete() }
            throw error
        }
    }

    private suspend fun <T> ZipOutputStream.writeJsonArray(
        section: BackupSection,
        data: Flow<T>,
        serializer: SerializationStrategy<T>,
    ) {
        data.onStart {
            putNextEntry(ZipEntry(section.entryName))
            write("[")
        }.onCompletion { error ->
            if (error == null) {
                write("]")
            }
            closeEntry()
            flush()
        }.collectIndexed { index, value ->
            if (index > 0) {
                write(",")
            }
            json.encodeToStream(serializer, value, this)
        }
    }

    private fun <T> InputStream.readJsonArray(
        serializer: DeserializationStrategy<T>,
    ): Sequence<T> = json.decodeToSequence(this, serializer, DecodeSequenceMode.ARRAY_WRAPPED)

    private fun InputStream.readMap(): Map<String, Any?> {
        val jo = JSONArray(readString()).getJSONObject(0)
        val map = ArrayMap<String, Any?>(jo.length())
        val keys = jo.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key] = jo.get(key)
        }
        return map
    }

    private fun ZipOutputStream.writeString(
        section: BackupSection,
        data: String,
    ) {
        putNextEntry(ZipEntry(section.entryName))
        try {
            write("[")
            write(data)
            write("]")
        } finally {
            closeEntry()
            flush()
        }
    }

    private fun OutputStream.write(str: String) = write(str.toByteArray())

    private fun InputStream.readString(): String = readBytes().decodeToString()

    private fun dumpSettings(): String {
        val map = settings.getAllValues().toMutableMap()
        map.remove(AppSettings.KEY_APP_PASSWORD)
        map.remove(AppSettings.KEY_PROXY_PASSWORD)
        map.remove(AppSettings.KEY_PROXY_LOGIN)
        map.remove(AppSettings.KEY_INCOGNITO_MODE)
        return JSONObject(map).toString()
    }

    private fun dumpReaderGridSettings(): String {
        return JSONObject(tapGridSettings.getAllValues()).toString()
    }

    private suspend fun MangaDatabase.upsertManga(manga: MangaBackup) {
        val tags = manga.tags.map { it.toEntity() }
        getTagsDao().upsert(tags)
        getMangaDao().upsert(manga.toEntity(), tags)
    }

    private suspend inline fun <T> Sequence<T>.restoreToDb(crossinline block: suspend MangaDatabase.(T) -> Unit): CompositeResult {
        return fold(CompositeResult.EMPTY) { result, item ->
            result + runCatchingCancellable {
                database.withTransaction {
                    database.block(item)
                }
            }
        }
    }

    private suspend inline fun <T> Sequence<T>.restoreWithoutTransaction(crossinline block: suspend (T) -> Unit): CompositeResult {
        return fold(CompositeResult.EMPTY) { result, item ->
            result + runCatchingCancellable {
                block(item)
            }
        }
    }
}


/**
 * Merge imported preferences with device-local values that must never be restored
 * from another device's backup.
 */
internal fun mergeRestoredSettings(
    restored: Map<String, *>,
    local: Map<String, *>,
): Map<String, *> {
    val protectedKeys = setOf(
        AppSettings.KEY_APP_PASSWORD,
        AppSettings.KEY_PROXY_PASSWORD,
        AppSettings.KEY_PROXY_LOGIN,
        AppSettings.KEY_INCOGNITO_MODE,
    )
    return restored.filterKeys { it !in protectedKeys } +
        local.filterKeys { it in protectedKeys }
}


/** Reject ambiguous ZIP paths and repeated entries before restoring their contents. */
internal fun validateBackupEntryName(
    name: String,
    isDirectory: Boolean,
    seenEntries: MutableSet<String>,
) {
    require(!isDirectory) { "Backup contains an unexpected directory entry" }
    require(
        name.isNotBlank() &&
            !name.startsWith('/') &&
            !name.contains('\\') &&
            name.split('/').none { it == ".." || it.isBlank() },
    ) { "Backup contains an unsafe entry name" }
    require(seenEntries.add(name.lowercase(java.util.Locale.ROOT))) {
        "Backup contains duplicate entries"
    }
}
