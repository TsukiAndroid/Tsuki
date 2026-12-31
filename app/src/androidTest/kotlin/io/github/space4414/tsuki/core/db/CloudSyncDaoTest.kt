package io.github.space4414.tsuki.core.db

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.space4414.tsuki.core.db.dao.CloudSyncDao
import io.github.space4414.tsuki.core.db.entity.CloudSyncStateEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CloudSyncDaoTest {

    @Test
    fun recordChangeKeepsStableIdentityAndAdvancesRevision() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, MangaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = database.getCloudSyncDao()

            dao.recordChange("history", "local-42", CloudSyncDao.OPERATION_UPSERT, 100L)
            val firstIdentity = dao.getIdentity("history", "local-42")
            val firstChanges = dao.getPendingChanges(10)

            assertNotEquals(null, firstIdentity)
            assertEquals(1L, firstIdentity!!.localRevision)
            assertEquals(1, firstChanges.size)
            assertEquals(firstIdentity.cloudId, firstChanges.single().cloudId)
            assertEquals(1L, firstChanges.single().revision)
            assertEquals(CloudSyncDao.OPERATION_UPSERT, firstChanges.single().operation)

            dao.recordChange("history", "local-42", CloudSyncDao.OPERATION_DELETE, 200L)
            val updatedIdentity = dao.getIdentity("history", "local-42")
            val pendingChanges = dao.getPendingChanges(10)

            assertEquals(firstIdentity.cloudId, updatedIdentity!!.cloudId)
            assertEquals(2L, updatedIdentity.localRevision)
            assertEquals(listOf(1L, 2L), pendingChanges.map { it.revision })
            assertEquals(
                listOf(CloudSyncDao.OPERATION_UPSERT, CloudSyncDao.OPERATION_DELETE),
                pendingChanges.map { it.operation },
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun invalidOperationsDoNotCreateJournalEntries() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, MangaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = database.getCloudSyncDao()
            try {
                dao.recordChange("history", "local-42", "INVALID", 100L)
                throw AssertionError("Invalid operation should be rejected")
            } catch (_: IllegalArgumentException) {
                // Expected: invalid operations must not enter the durable outbox.
            }

            assertEquals(0, dao.getPendingChangeCount())
            assertEquals(null, dao.getIdentity("history", "local-42"))
        } finally {
            database.close()
        }
    }
    @Test
    fun syncCheckpointAdvancesOnlyWhenExplicitlyCommittedAndBaselineIsSticky() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, MangaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.getCloudSyncDao()
            dao.upsertSyncState(
                CloudSyncStateEntity(
                    accountId = "account-a",
                    deviceId = "device-a",
                    createdAt = 100L,
                    updatedAt = 100L,
                ),
            )
            dao.commitRemoteCursor("account-a", "cursor-page-1", 200L, false)
            val firstPage = dao.getSyncState("account-a")!!
            assertEquals("cursor-page-1", firstPage.remoteCursor)
            assertEquals(200L, firstPage.lastSuccessfulSyncAt)
            assertEquals(false, firstPage.baselineComplete)

            dao.commitRemoteCursor("account-a", "cursor-page-2", 300L, true)
            dao.commitRemoteCursor("account-a", "cursor-page-3", 400L, false)
            val completed = dao.getSyncState("account-a")!!
            assertEquals("cursor-page-3", completed.remoteCursor)
            assertEquals(400L, completed.lastSuccessfulSyncAt)
            assertEquals(true, completed.baselineComplete)
            assertEquals("device-a", completed.deviceId)
        } finally {
            database.close()
        }
    }

    @Test
    fun syncCheckpointsAreIsolatedPerAccount() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, MangaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.getCloudSyncDao()
            dao.upsertSyncState(CloudSyncStateEntity(
                accountId = "account-a", deviceId = "device-a",
                remoteCursor = "cursor-a", createdAt = 10L, updatedAt = 10L,
            ))
            dao.upsertSyncState(CloudSyncStateEntity(
                accountId = "account-b", deviceId = "device-b",
                remoteCursor = "cursor-b", createdAt = 20L, updatedAt = 20L,
            ))
            assertEquals("cursor-a", dao.getSyncState("account-a")!!.remoteCursor)
            assertEquals("cursor-b", dao.getSyncState("account-b")!!.remoteCursor)
            assertEquals(1, dao.deleteSyncState("account-a"))
            assertEquals(null, dao.getSyncState("account-a"))
            assertEquals("cursor-b", dao.getSyncState("account-b")!!.remoteCursor)
        } finally {
            database.close()
        }
    }
}
