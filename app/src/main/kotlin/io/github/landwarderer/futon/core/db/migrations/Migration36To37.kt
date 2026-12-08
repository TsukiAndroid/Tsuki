package io.github.landwarderer.futon.core.db.migrations
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
/**
 * Captures approximate pre-Moonlog reading progress without assigning it to a year,
 * and schedules the one-time Moonlog welcome for existing installs.
 */
class Migration36To37 : Migration(36, 37) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS wrapped_legacy_progress (
                manga_id INTEGER NOT NULL, estimated_chapters INTEGER NOT NULL,
                series_title TEXT NOT NULL, source_title TEXT NOT NULL,
                is_nsfw INTEGER NOT NULL, last_read_at INTEGER NOT NULL,
                PRIMARY KEY(manga_id)
            )
        """.trimIndent())
        db.execSQL("""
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
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS wrapped_meta (
                `key` TEXT NOT NULL, value TEXT NOT NULL, PRIMARY KEY(`key`)
            )
        """.trimIndent())
        db.execSQL("INSERT OR REPLACE INTO wrapped_meta (`key`, value) VALUES ('welcome_pending', '1')")
    }
}
