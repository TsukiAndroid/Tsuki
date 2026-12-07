package io.github.landwarderer.futon.core.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds local, durable source data for Tsuki Wrapped.
 * No foreign keys are used so reading-history cleanup cannot cascade into
 * yearly recap records.
 */
class Migration33To34 : Migration(33, 34) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS wrapped_reading_events (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                manga_id INTEGER NOT NULL,
                chapter_id INTEGER NOT NULL,
                occurred_at INTEGER NOT NULL,
                series_title TEXT NOT NULL,
                source_title TEXT NOT NULL,
                is_nsfw INTEGER NOT NULL,
                content_type TEXT NOT NULL DEFAULT 'UNKNOWN',
                chapter_number REAL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_wrapped_reading_events_occurred_at ON wrapped_reading_events(occurred_at)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_wrapped_reading_events_manga_id_occurred_at ON wrapped_reading_events(manga_id, occurred_at)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_wrapped_reading_events_chapter_id_manga_id ON wrapped_reading_events(chapter_id, manga_id)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS wrapped_reading_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                manga_id INTEGER NOT NULL,
                started_at INTEGER NOT NULL,
                ended_at INTEGER NOT NULL,
                duration_ms INTEGER NOT NULL,
                pages_read INTEGER NOT NULL,
                chapters_completed INTEGER NOT NULL,
                series_title TEXT NOT NULL,
                source_title TEXT NOT NULL,
                is_nsfw INTEGER NOT NULL,
                content_type TEXT NOT NULL DEFAULT 'UNKNOWN'
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_wrapped_reading_sessions_started_at ON wrapped_reading_sessions(started_at)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_wrapped_reading_sessions_manga_id_started_at ON wrapped_reading_sessions(manga_id, started_at)")
    }
}
