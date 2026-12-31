package io.github.space4414.tsuki.core.db

import android.content.Context
import androidx.room.Database
import androidx.room.InvalidationTracker
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import io.github.space4414.tsuki.bookmarks.data.BookmarkEntity
import io.github.space4414.tsuki.bookmarks.data.BookmarksDao
import io.github.space4414.tsuki.core.db.dao.CloudSyncDao
import io.github.space4414.tsuki.core.db.dao.ChaptersDao
import io.github.space4414.tsuki.core.db.dao.ExternalExtensionRepoDao
import io.github.space4414.tsuki.core.db.dao.MangaDao
import io.github.space4414.tsuki.core.db.dao.MangaSourcesDao
import io.github.space4414.tsuki.core.db.dao.PreferencesDao
import io.github.space4414.tsuki.core.db.dao.TagsDao
import io.github.space4414.tsuki.core.db.dao.TrackLogsDao
import io.github.space4414.tsuki.core.db.entity.CloudChangeEntity
import io.github.space4414.tsuki.core.db.entity.CloudIdentityEntity
import io.github.space4414.tsuki.core.db.entity.CloudSyncStateEntity
import io.github.space4414.tsuki.core.db.entity.ChapterEntity
import io.github.space4414.tsuki.core.db.entity.ExternalExtensionRepoEntity
import io.github.space4414.tsuki.core.db.entity.MangaEntity
import io.github.space4414.tsuki.core.db.entity.MangaPrefsEntity
import io.github.space4414.tsuki.core.db.entity.MangaSourceEntity
import io.github.space4414.tsuki.core.db.entity.MangaTagsEntity
import io.github.space4414.tsuki.core.db.entity.TagEntity
import io.github.space4414.tsuki.core.db.migrations.Migration10To11
import io.github.space4414.tsuki.core.db.migrations.Migration11To12
import io.github.space4414.tsuki.core.db.migrations.Migration12To13
import io.github.space4414.tsuki.core.db.migrations.Migration13To14
import io.github.space4414.tsuki.core.db.migrations.Migration14To15
import io.github.space4414.tsuki.core.db.migrations.Migration15To16
import io.github.space4414.tsuki.core.db.migrations.Migration16To17
import io.github.space4414.tsuki.core.db.migrations.Migration17To18
import io.github.space4414.tsuki.core.db.migrations.Migration18To19
import io.github.space4414.tsuki.core.db.migrations.Migration19To20
import io.github.space4414.tsuki.core.db.migrations.Migration1To2
import io.github.space4414.tsuki.core.db.migrations.Migration20To21
import io.github.space4414.tsuki.core.db.migrations.Migration21To22
import io.github.space4414.tsuki.core.db.migrations.Migration22To23
import io.github.space4414.tsuki.core.db.migrations.Migration23To24
import io.github.space4414.tsuki.core.db.migrations.Migration24To23
import io.github.space4414.tsuki.core.db.migrations.Migration24To25
import io.github.space4414.tsuki.core.db.migrations.Migration25To26
import io.github.space4414.tsuki.core.db.migrations.Migration26To27
import io.github.space4414.tsuki.core.db.migrations.Migration27To28
import io.github.space4414.tsuki.core.db.migrations.Migration28To29
import io.github.space4414.tsuki.core.db.migrations.Migration29To30
import io.github.space4414.tsuki.core.db.migrations.Migration30To31
import io.github.space4414.tsuki.core.db.migrations.Migration31To32
import io.github.space4414.tsuki.core.db.migrations.Migration32To33
import io.github.space4414.tsuki.core.db.migrations.Migration33To34
import io.github.space4414.tsuki.core.db.migrations.Migration34To35
import io.github.space4414.tsuki.core.db.migrations.Migration35To36
import io.github.space4414.tsuki.core.db.dao.WebViewSourceDao
import io.github.space4414.tsuki.core.db.entity.WebViewSourceEntity
import io.github.space4414.tsuki.core.db.migrations.Migration2To3
import io.github.space4414.tsuki.core.db.migrations.Migration3To4
import io.github.space4414.tsuki.core.db.migrations.Migration4To5
import io.github.space4414.tsuki.core.db.migrations.Migration5To6
import io.github.space4414.tsuki.core.db.migrations.Migration6To7
import io.github.space4414.tsuki.core.db.migrations.Migration7To8
import io.github.space4414.tsuki.core.db.migrations.Migration8To9
import io.github.space4414.tsuki.core.db.migrations.Migration9To10
import io.github.space4414.tsuki.core.util.ext.processLifecycleScope
import io.github.space4414.tsuki.favourites.data.FavouriteCategoriesDao
import io.github.space4414.tsuki.favourites.data.FavouriteCategoryEntity
import io.github.space4414.tsuki.favourites.data.FavouriteEntity
import io.github.space4414.tsuki.favourites.data.FavouritesDao
import io.github.space4414.tsuki.history.data.HistoryDao
import io.github.space4414.tsuki.history.data.HistoryEntity
import io.github.space4414.tsuki.local.data.index.LocalMangaIndexDao
import io.github.space4414.tsuki.local.data.index.LocalMangaIndexEntity
import io.github.space4414.tsuki.scrobbling.common.data.ScrobblingDao
import io.github.space4414.tsuki.scrobbling.common.data.ScrobblingEntity
import io.github.space4414.tsuki.stats.data.StatsDao
import io.github.space4414.tsuki.stats.data.StatsEntity
import io.github.space4414.tsuki.moonlog.data.ReadingEventEntity
import io.github.space4414.tsuki.moonlog.data.ReadingSessionEntity
import io.github.space4414.tsuki.moonlog.data.LegacyProgressEntity
import io.github.space4414.tsuki.moonlog.data.MoonlogMetaEntity
import io.github.space4414.tsuki.moonlog.data.MoonlogDao
import io.github.space4414.tsuki.core.db.migrations.Migration36To37
import io.github.space4414.tsuki.core.db.migrations.Migration37To38
import io.github.space4414.tsuki.core.db.migrations.Migration38To39
import io.github.space4414.tsuki.suggestions.data.SuggestionDao
import io.github.space4414.tsuki.suggestions.data.SuggestionEntity
import io.github.space4414.tsuki.tracker.data.TrackEntity
import io.github.space4414.tsuki.tracker.data.TrackLogEntity
import io.github.space4414.tsuki.tracker.data.TracksDao
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

const val DATABASE_VERSION = 39

@Database(
	entities = [
		MangaEntity::class, TagEntity::class, HistoryEntity::class, MangaTagsEntity::class, ChapterEntity::class,
		FavouriteCategoryEntity::class, FavouriteEntity::class, MangaPrefsEntity::class, TrackEntity::class,
		TrackLogEntity::class, SuggestionEntity::class, BookmarkEntity::class, ScrobblingEntity::class,
		MangaSourceEntity::class, StatsEntity::class, LocalMangaIndexEntity::class, ExternalExtensionRepoEntity::class,
		WebViewSourceEntity::class, ReadingEventEntity::class, ReadingSessionEntity::class,
        LegacyProgressEntity::class, MoonlogMetaEntity::class, CloudIdentityEntity::class, CloudChangeEntity::class,
        CloudSyncStateEntity::class,
	],
	version = DATABASE_VERSION,
)
abstract class MangaDatabase : RoomDatabase() {

	abstract fun getCloudSyncDao(): CloudSyncDao

	abstract fun getHistoryDao(): HistoryDao

	abstract fun getTagsDao(): TagsDao

	abstract fun getMangaDao(): MangaDao

	abstract fun getFavouritesDao(): FavouritesDao

	abstract fun getPreferencesDao(): PreferencesDao

	abstract fun getFavouriteCategoriesDao(): FavouriteCategoriesDao

	abstract fun getTracksDao(): TracksDao

	abstract fun getTrackLogsDao(): TrackLogsDao

	abstract fun getSuggestionDao(): SuggestionDao

	abstract fun getBookmarksDao(): BookmarksDao

	abstract fun getScrobblingDao(): ScrobblingDao

	abstract fun getSourcesDao(): MangaSourcesDao

	abstract fun getStatsDao(): StatsDao

	abstract fun getLocalMangaIndexDao(): LocalMangaIndexDao

	abstract fun getChaptersDao(): ChaptersDao

	abstract fun getExternalExtensionRepoDao(): ExternalExtensionRepoDao

	abstract fun webViewSourceDao(): WebViewSourceDao

	abstract fun getMoonlogDao(): MoonlogDao
}

fun getDatabaseMigrations(context: Context): Array<Migration> = arrayOf(
	Migration1To2(),
	Migration2To3(),
	Migration3To4(),
	Migration4To5(),
	Migration5To6(),
	Migration6To7(),
	Migration7To8(),
	Migration8To9(),
	Migration9To10(),
	Migration10To11(),
	Migration11To12(),
	Migration12To13(),
	Migration13To14(),
	Migration14To15(),
	Migration15To16(),
	Migration16To17(context),
	Migration17To18(),
	Migration18To19(),
	Migration19To20(),
	Migration20To21(),
	Migration21To22(),
	Migration22To23(),
	Migration23To24(),
	Migration24To23(),
	Migration24To25(),
	Migration25To26(),
	Migration26To27(),
	Migration27To28(),
	Migration28To29(),
Migration29To30(),
Migration30To31(),
Migration31To32(),
Migration32To33(),
	Migration33To34(),
	Migration34To35(),
	Migration35To36(),
    Migration36To37(),
    Migration37To38(),
    Migration38To39(),
)

fun MangaDatabase(context: Context): MangaDatabase = Room
	.databaseBuilder(context, MangaDatabase::class.java, "futon-db")
	.addMigrations(*getDatabaseMigrations(context))
	.addCallback(DatabasePrePopulateCallback(context.resources))
	.build()

fun InvalidationTracker.removeObserverAsync(observer: InvalidationTracker.Observer) {
	val scope = processLifecycleScope
	if (scope.isActive) {
		processLifecycleScope.launch(Dispatchers.IO, CoroutineStart.ATOMIC) {
			removeObserver(observer)
		}
	}
}
