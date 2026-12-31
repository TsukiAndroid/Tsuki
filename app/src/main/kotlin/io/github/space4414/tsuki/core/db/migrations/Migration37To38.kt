package io.github.space4414.tsuki.core.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the local identity map and durable change outbox used by Tsuki Cloud.
 * Existing user data is not uploaded or modified by this migration.
 */
class Migration37To38 : Migration(37, 38) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cloud_identity_map (
                entity_type TEXT NOT NULL,
                local_id TEXT NOT NULL,
                cloud_id TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                local_revision INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(entity_type, local_id)
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS index_cloud_identity_map_cloud_id " +
                "ON cloud_identity_map(cloud_id)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cloud_change_journal (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                entity_type TEXT NOT NULL,
                cloud_id TEXT NOT NULL,
                operation TEXT NOT NULL,
                revision INTEGER NOT NULL,
                changed_at INTEGER NOT NULL,
                acknowledged_at INTEGER
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS " +
                "index_cloud_change_journal_entity_type_cloud_id_revision " +
                "ON cloud_change_journal(entity_type, cloud_id, revision)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_cloud_change_journal_acknowledged_at_id " +
                "ON cloud_change_journal(acknowledged_at, id)",
        )
    }
}
