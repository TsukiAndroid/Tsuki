package io.github.space4414.tsuki.core.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import io.github.space4414.tsuki.core.db.entity.CloudChangeEntity
import io.github.space4414.tsuki.core.db.entity.CloudIdentityEntity
import io.github.space4414.tsuki.core.db.entity.CloudSyncStateEntity
import java.util.UUID

/**
 * Storage primitives for Tsuki Cloud's local identity map and durable outbox.
 *
 * Callers must append the change in the same Room transaction as the user-data
 * mutation. Network acknowledgement must only happen after the server confirms
 * that the corresponding revision is durably committed.
 */
@Dao
interface CloudSyncDao {

    @Query(
        "SELECT * FROM cloud_identity_map " +
            "WHERE entity_type = :entityType AND local_id = :localId LIMIT 1",
    )
    suspend fun getIdentity(entityType: String, localId: String): CloudIdentityEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertIdentity(identity: CloudIdentityEntity)

    @Update
    suspend fun updateIdentity(identity: CloudIdentityEntity): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun appendChange(change: CloudChangeEntity): Long

    @Query(
        "SELECT * FROM cloud_change_journal " +
            "WHERE acknowledged_at IS NULL ORDER BY id ASC LIMIT :limit",
    )
    suspend fun getPendingChanges(limit: Int): List<CloudChangeEntity>

    @Query(
        "UPDATE cloud_change_journal SET acknowledged_at = :acknowledgedAt " +
            "WHERE id IN (:changeIds) AND acknowledged_at IS NULL",
    )
    suspend fun acknowledgeChanges(changeIds: List<Long>, acknowledgedAt: Long)

    @Query("SELECT * FROM cloud_sync_state WHERE account_id = :accountId LIMIT 1")
    suspend fun getSyncState(accountId: String): CloudSyncStateEntity?

    @androidx.room.Upsert
    suspend fun upsertSyncState(state: CloudSyncStateEntity)

    /**
     * Commits the opaque server cursor only after the caller has applied the
     * corresponding page in the same outer Room transaction.
     */
    @Transaction
    suspend fun commitRemoteCursor(
        accountId: String,
        nextCursor: String?,
        syncedAt: Long,
        baselineComplete: Boolean,
    ) {
        require(accountId.isNotBlank())
        val current = requireNotNull(getSyncState(accountId)) {
            "Initialize the account sync state before committing a cursor."
        }
        upsertSyncState(
            current.copy(
                remoteCursor = nextCursor,
                lastSuccessfulSyncAt = syncedAt,
                baselineComplete = current.baselineComplete || baselineComplete,
                updatedAt = syncedAt,
            ),
        )
    }

    @Query("DELETE FROM cloud_sync_state WHERE account_id = :accountId")
    suspend fun deleteSyncState(accountId: String): Int

    @Query("SELECT COUNT(*) FROM cloud_change_journal WHERE acknowledged_at IS NULL")
    suspend fun getPendingChangeCount(): Int

    @Query(
        "DELETE FROM cloud_change_journal " +
            "WHERE acknowledged_at IS NOT NULL AND acknowledged_at < :olderThan",
    )
    suspend fun pruneAcknowledgedChanges(olderThan: Long): Int

    /**
     * Records a local mutation in the durable outbox. Must be called inside
     * the same Room transaction as the corresponding user-data mutation.
     */
    @Transaction
    suspend fun recordChange(
        entityType: String,
        localId: String,
        operation: String,
        changedAt: Long,
    ): Long {
        require(entityType.isNotBlank())
        require(localId.isNotBlank())
        require(operation == OPERATION_UPSERT || operation == OPERATION_DELETE)
        val current = getIdentity(entityType, localId)
        if (current == null) {
            val identity = CloudIdentityEntity(
                entityType = entityType,
                localId = localId,
                cloudId = UUID.randomUUID().toString(),
                createdAt = changedAt,
                localRevision = 1,
            )
            insertIdentity(identity)
            return appendChange(
                CloudChangeEntity(
                    entityType = entityType,
                    cloudId = identity.cloudId,
                    operation = operation,
                    revision = 1,
                    changedAt = changedAt,
                ),
            )
        }
        val nextRevision = current.localRevision + 1
        check(updateIdentity(current.copy(localRevision = nextRevision)) == 1)
        return appendChange(
            CloudChangeEntity(
                entityType = entityType,
                cloudId = current.cloudId,
                operation = operation,
                revision = nextRevision,
                changedAt = changedAt,
            ),
        )
    }

    @Transaction
    suspend fun createIdentityAndAppendChange(
        identity: CloudIdentityEntity,
        operation: String,
        changedAt: Long,
    ): Long {
        require(operation == OPERATION_UPSERT || operation == OPERATION_DELETE)
        require(identity.cloudId.isNotBlank())
        require(identity.localRevision == 0L)
        insertIdentity(identity.copy(localRevision = 1))
        return appendChange(
            CloudChangeEntity(
                entityType = identity.entityType,
                cloudId = identity.cloudId,
                operation = operation,
                revision = 1,
                changedAt = changedAt,
            ),
        )
    }

    @Transaction
    suspend fun appendChangeAndAdvanceIdentity(
        identity: CloudIdentityEntity,
        operation: String,
        changedAt: Long,
    ): Long {
        require(operation == OPERATION_UPSERT || operation == OPERATION_DELETE)
        require(identity.cloudId.isNotBlank())
        val nextRevision = identity.localRevision + 1
        check(updateIdentity(identity.copy(localRevision = nextRevision)) == 1) {
            "Cloud identity does not exist; create it before appending changes."
        }
        return appendChange(
            CloudChangeEntity(
                entityType = identity.entityType,
                cloudId = identity.cloudId,
                operation = operation,
                revision = nextRevision,
                changedAt = changedAt,
            ),
        )
    }

    companion object {
        const val OPERATION_UPSERT = "UPSERT"
        const val OPERATION_DELETE = "DELETE"
    }
}
