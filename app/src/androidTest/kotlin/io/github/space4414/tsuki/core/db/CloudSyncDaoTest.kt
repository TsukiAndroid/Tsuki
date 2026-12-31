package io.github.space4414.tsuki.core.db

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.space4414.tsuki.core.db.dao.CloudSyncDao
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
}
