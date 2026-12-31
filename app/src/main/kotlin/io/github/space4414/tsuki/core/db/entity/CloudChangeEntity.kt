package io.github.space4414.tsuki.core.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Durable local outbox for cloud changes.
 *
 * Rows intentionally contain identifiers and operation metadata only. Plaintext
 * user data and encryption material must never be stored in this journal.
 */
@Entity(
    tableName = "cloud_change_journal",
    indices = [
        Index(value = ["entity_type", "cloud_id", "revision"], unique = true),
        Index(value = ["acknowledged_at", "id"]),
    ],
)
data class CloudChangeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "entity_type")
    val entityType: String,
    @ColumnInfo(name = "cloud_id")
    val cloudId: String,
    /** UPSERT or DELETE. Kept as text for forward-compatible migrations. */
    val operation: String,
    val revision: Long,
    @ColumnInfo(name = "changed_at")
    val changedAt: Long,
    @ColumnInfo(name = "acknowledged_at")
    val acknowledgedAt: Long? = null,
)
