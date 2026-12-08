package io.github.landwarderer.futon.moonlog.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
abstract class MoonlogDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertCompletedChapter(event: ReadingEventEntity): Long

    @Insert
    abstract suspend fun insertSession(session: ReadingSessionEntity): Long

    @Query("""
        INSERT OR IGNORE INTO wrapped_reading_sessions (
            manga_id, started_at, ended_at, duration_ms, pages_read,
            chapters_completed, series_title, source_title, is_nsfw,
            content_type, legacy_key
        )
        SELECT
            stats.manga_id,
            stats.started_at,
            stats.started_at + MAX(COALESCE(stats.duration, 0), 0),
            MAX(COALESCE(stats.duration, 0), 0),
            MAX(COALESCE(stats.pages, 0), 0),
            0,
            COALESCE(NULLIF(manga.title, ''), 'Unknown series'),
            COALESCE(NULLIF(manga.source, ''), 'Unknown source'),
            COALESCE(manga.nsfw, 0),
            'UNKNOWN',
            CAST(stats.manga_id AS TEXT) || ':' || CAST(stats.started_at AS TEXT)
        FROM stats
        INNER JOIN manga ON manga.manga_id = stats.manga_id
        WHERE NOT EXISTS (
            SELECT 1 FROM wrapped_reading_sessions AS existing
            WHERE existing.manga_id = stats.manga_id
              AND ABS(existing.started_at - stats.started_at) <= 15000
        )
    """)
    abstract suspend fun importLegacyStats()

    @Query("""
        SELECT * FROM wrapped_reading_events
        WHERE occurred_at >= :startInclusive AND occurred_at < :endExclusive
        ORDER BY occurred_at ASC
    """)
    abstract suspend fun getEventsForYear(startInclusive: Long, endExclusive: Long): List<ReadingEventEntity>

    @Query("""
        SELECT * FROM wrapped_reading_sessions
        WHERE started_at >= :startInclusive AND started_at < :endExclusive
        ORDER BY started_at ASC
    """)
    abstract suspend fun getSessionsForYear(startInclusive: Long, endExclusive: Long): List<ReadingSessionEntity>

    /** Snapshot saved History progress once; it has no reliable chapter timestamps. */
    @Query("""
        INSERT OR IGNORE INTO wrapped_legacy_progress
            (manga_id, estimated_chapters, series_title, source_title, is_nsfw, last_read_at)
        SELECT history.manga_id,
            CAST(ROUND(MAX(0.0, MIN(1.0, history.percent)) * MAX(history.chapters, 0)) AS INTEGER),
            COALESCE(NULLIF(manga.title, ''), 'Unknown series'),
            COALESCE(NULLIF(manga.source, ''), 'Unknown source'),
            COALESCE(manga.nsfw, 0), history.updated_at
        FROM history INNER JOIN manga ON manga.manga_id = history.manga_id
        WHERE history.deleted_at = 0 AND history.chapters > 0 AND history.percent > 0
          AND CAST(ROUND(MAX(0.0, MIN(1.0, history.percent)) * MAX(history.chapters, 0)) AS INTEGER) > 0
    """)
    abstract suspend fun importLegacyHistoryProgress()

    @Query("SELECT cover_url FROM manga WHERE manga_id = :mangaId LIMIT 1")
    abstract suspend fun getCoverUrl(mangaId: Long): String?

    @Query("SELECT * FROM wrapped_legacy_progress WHERE estimated_chapters > 0")
    abstract suspend fun getLegacyProgress(): List<LegacyProgressEntity>

    @Query("DELETE FROM wrapped_legacy_progress")
    abstract suspend fun clearLegacyProgress()

    @Query("DELETE FROM wrapped_legacy_progress WHERE last_read_at >= :timestamp")
    abstract suspend fun deleteLegacyProgressAfter(timestamp: Long)

    @Query("DELETE FROM wrapped_legacy_progress WHERE manga_id NOT IN (SELECT DISTINCT manga_id FROM favourites WHERE deleted_at = 0)")
    abstract suspend fun deleteLegacyProgressForNonFavorites()

    @Query("SELECT EXISTS(SELECT 1 FROM wrapped_meta WHERE `key` = 'welcome_pending' AND value = '1')")
    abstract suspend fun isMoonlogWelcomePending(): Boolean

    @Query("DELETE FROM wrapped_meta WHERE `key` = 'welcome_pending'")
    abstract suspend fun markMoonlogWelcomeShown()

    @Query("INSERT OR REPLACE INTO wrapped_meta (`key`, value) VALUES ('welcome_pending', '1')")
    abstract suspend fun setMoonlogWelcomePending()

    @Query("SELECT COUNT(*) FROM wrapped_reading_events")
    abstract fun observeEventCount(): Flow<Int>

    @Query("DELETE FROM wrapped_reading_events")
    abstract suspend fun clearEvents()

    @Query("DELETE FROM wrapped_reading_sessions")
    abstract suspend fun clearSessions()

    @Query("DELETE FROM wrapped_reading_events WHERE occurred_at >= :timestamp")
    abstract suspend fun deleteEventsAfter(timestamp: Long)

    @Query("DELETE FROM wrapped_reading_sessions WHERE ended_at >= :timestamp")
    abstract suspend fun deleteSessionsEndingAfter(timestamp: Long)

    @Query("DELETE FROM wrapped_reading_events WHERE manga_id NOT IN (SELECT DISTINCT manga_id FROM favourites WHERE deleted_at = 0)")
    abstract suspend fun deleteEventsForNonFavorites()

    @Query("DELETE FROM wrapped_reading_sessions WHERE manga_id NOT IN (SELECT DISTINCT manga_id FROM favourites WHERE deleted_at = 0)")
    abstract suspend fun deleteSessionsForNonFavorites()
}
