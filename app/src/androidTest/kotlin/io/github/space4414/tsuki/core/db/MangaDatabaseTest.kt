package io.github.space4414.tsuki.core.db

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import io.github.space4414.tsuki.core.db.migrations.Migration37To38
import io.github.space4414.tsuki.core.db.migrations.Migration38To39

@RunWith(AndroidJUnit4::class)
class MangaDatabaseTest {

	@get:Rule
	val helper: MigrationTestHelper = MigrationTestHelper(
		InstrumentationRegistry.getInstrumentation(),
		MangaDatabase::class.java,
	)

	private val migrations = getDatabaseMigrations(InstrumentationRegistry.getInstrumentation().targetContext)

	@Test
	fun versions() {
		assertEquals(1, migrations.first().startVersion)
		repeat(migrations.size) { i ->
			assertEquals(i + 1, migrations[i].startVersion)
			assertEquals(i + 2, migrations[i].endVersion)
		}
		assertEquals(DATABASE_VERSION, migrations.last().endVersion)
	}

	@Test
	fun migrateAll() {
		helper.createDatabase(TEST_DB, 1).close()
		for (migration in migrations) {
			helper.runMigrationsAndValidate(
				TEST_DB,
				migration.endVersion,
				true,
				migration,
			).close()
		}
	}

	@Test
	fun cloudFoundationTablesAreCreatedWithoutBackfillingData() {
		helper.createDatabase(TEST_DB, 37).close()
		helper.runMigrationsAndValidate(TEST_DB, 38, true, Migration37To38()).use { db ->
			listOf("cloud_identity_map", "cloud_change_journal").forEach { table ->
				db.query("SELECT COUNT(*) FROM $table").use { cursor ->
					check(cursor.moveToFirst())
					assertEquals(0, cursor.getInt(0))
				}
			}
		}
	}

    @Test
    fun upgradeFromVersion37To39CreatesCompleteCloudSchema() {
        helper.createDatabase(TEST_DB, 37).close()
        helper.runMigrationsAndValidate(
            TEST_DB,
            39,
            true,
            Migration37To38(),
            Migration38To39(),
        ).use { db ->
            listOf("cloud_identity_map", "cloud_change_journal", "cloud_sync_state").forEach { table ->
                db.query("SELECT COUNT(*) FROM $table").use { cursor ->
                    check(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
            }
            db.query("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'manga'").use { cursor ->
                check(cursor.moveToFirst())
            }
        }
    }

    @Test
    fun cloudSyncCheckpointMigrationCreatesEmptyStateTable() {
        helper.createDatabase(TEST_DB, 38).close()
        helper.runMigrationsAndValidate(TEST_DB, 39, true, Migration38To39()).use { db ->
            db.query("SELECT COUNT(*) FROM cloud_sync_state").use { cursor ->
                check(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
        }
    }

    @Test
    fun prePopulate() {
		val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
		helper.createDatabase(TEST_DB, DATABASE_VERSION).use {
			DatabasePrePopulateCallback(resources).onCreate(it)
		}
	}

	private companion object {

		const val TEST_DB = "test-db"
	}
}
