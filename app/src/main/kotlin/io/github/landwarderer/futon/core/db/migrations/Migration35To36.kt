package io.github.landwarderer.futon.core.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Imports historical reader sessions from the legacy Stats table.
 * Stats has reliable timestamps, durations and page counts, but no chapter
 * completion timestamps. Imported rows therefore never invent chapter counts.
 */
class Migration35To36 : Migration(35, 36) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE wrapped_reading_sessions ADD COLUMN legacy_key TEXT")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_wrapped_reading_sessions_legacy_key ON wrapped_reading_sessions(legacy_key)")
        db.execSQL("""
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
        """.trimIndent())
    }
}
