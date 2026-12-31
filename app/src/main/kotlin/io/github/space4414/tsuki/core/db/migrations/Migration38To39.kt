package io.github.space4414.tsuki.core.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the opaque per-account cursor/checkpoint used by the incremental sync engine.
 * Existing library data and the local outbox are left untouched.
 */
class Migration38To39 : Migration(38, 39) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cloud_sync_state (
                account_id TEXT NOT NULL,
                device_id TEXT NOT NULL,
                remote_cursor TEXT,
                last_successful_sync_at INTEGER,
                baseline_complete INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(account_id)
            )
            """.trimIndent(),
        )
    }
}
