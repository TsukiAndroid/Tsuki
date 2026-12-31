package io.github.space4414.tsuki.core.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Per-account local sync checkpoint.
 *
 * The cursor is opaque server metadata. No account password, session token,
 * encryption key, recovery secret, or plaintext library data belongs here.
 */
@Entity(tableName = "cloud_sync_state")
data class CloudSyncStateEntity(
    @PrimaryKey
    @ColumnInfo(name = "account_id")
    val accountId: String,
    @ColumnInfo(name = "device_id")
    val deviceId: String,
    @ColumnInfo(name = "remote_cursor")
    val remoteCursor: String? = null,
    @ColumnInfo(name = "last_successful_sync_at")
    val lastSuccessfulSyncAt: Long? = null,
    @ColumnInfo(name = "baseline_complete", defaultValue = "0")
    val baselineComplete: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)
