package io.github.space4414.tsuki.core.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Maps a local record key to an opaque, stable Tsuki Cloud identifier.
 *
 * Local database IDs are never sent to the cloud as record identities.
 */
@Entity(
    tableName = "cloud_identity_map",
    primaryKeys = ["entity_type", "local_id"],
    indices = [Index(value = ["cloud_id"], unique = true)],
)
data class CloudIdentityEntity(
    @ColumnInfo(name = "entity_type")
    val entityType: String,
    @ColumnInfo(name = "local_id")
    val localId: String,
    @ColumnInfo(name = "cloud_id")
    val cloudId: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "local_revision")
    val localRevision: Long = 0,
)
