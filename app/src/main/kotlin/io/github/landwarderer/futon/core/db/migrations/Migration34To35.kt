package io.github.landwarderer.futon.core.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds metadata snapshots used by genre and source-status Moonlog insights. */
class Migration34To35 : Migration(34, 35) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE wrapped_reading_events ADD COLUMN genre_tags TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE wrapped_reading_events ADD COLUMN series_state TEXT NOT NULL DEFAULT 'UNKNOWN'")
    }
}
