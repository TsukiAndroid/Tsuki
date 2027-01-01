package io.github.space4414.tsuki.settings.backup

import android.content.res.AssetManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import io.github.space4414.tsuki.SampleData
import io.github.space4414.tsuki.backups.data.BackupRepository
import io.github.space4414.tsuki.backups.domain.AppBackupAgent
import io.github.space4414.tsuki.backups.domain.BackupSection
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.db.MangaDatabase
import io.github.space4414.tsuki.core.db.entity.toEntity
import io.github.space4414.tsuki.core.db.entity.toMangaTags
import io.github.space4414.tsuki.favourites.domain.FavouritesRepository
import io.github.space4414.tsuki.history.data.HistoryRepository
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import org.koitharu.kotatsu.parsers.model.MangaSource
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AppBackupAgentTest {

	@get:Rule
	var hiltRule = HiltAndroidRule(this)

	@Inject
	lateinit var historyRepository: HistoryRepository

	@Inject
	lateinit var favouritesRepository: FavouritesRepository

	@Inject
	lateinit var backupRepository: BackupRepository

	@Inject
	lateinit var database: MangaDatabase

	@Inject
	lateinit var settings: AppSettings

	@Before
	fun setUp() {
		hiltRule.inject()
		database.clearAllTables()
	}

	@Test
	fun backupAndRestore() = runTest {
		val category = favouritesRepository.createCategory(
			title = SampleData.favouriteCategory.title,
			sortOrder = SampleData.favouriteCategory.order,
			isTrackerEnabled = SampleData.favouriteCategory.isTrackingEnabled,
			isVisibleOnShelf = SampleData.favouriteCategory.isVisibleInLibrary,
		)
		favouritesRepository.addToCategory(categoryId = category.id, mangas = listOf(SampleData.manga))
		historyRepository.addOrUpdate(
			manga = SampleData.mangaDetails,
			chapterId = SampleData.mangaDetails.chapters!![2].id,
			page = 3,
			scroll = 40,
			percent = 0.2f,
			force = false,
		)
		val history = checkNotNull(historyRepository.getOne(SampleData.manga))

		val agent = AppBackupAgent()
		val backup = agent.createBackupFile(
			context = InstrumentationRegistry.getInstrumentation().targetContext,
			repository = backupRepository,
		)

		database.clearAllTables()
		assertTrue(favouritesRepository.getAllManga().isEmpty())
		assertNull(historyRepository.getLastOrNull())

		backup.inputStream().use {
			agent.restoreBackupFile(it.fd, backup.length(), backupRepository)
		}

		assertEquals(category, favouritesRepository.getCategory(category.id))
		assertEquals(history, historyRepository.getOne(SampleData.manga))
		assertEquals(listOf(SampleData.manga), favouritesRepository.getManga(category.id))

		val allTags = database.getTagsDao().findTags(SampleData.tag.source.name).toMangaTags()
		assertTrue(SampleData.tag in allTags)
	}

	@Test
	fun restorePreservesLocalCredentialsAndPrivacySettings() = runTest {
		settings.upsertAll(
			mapOf(
				AppSettings.KEY_APP_PASSWORD to "backup-password",
				AppSettings.KEY_PROXY_LOGIN to "backup-login",
				AppSettings.KEY_PROXY_PASSWORD to "backup-proxy-password",
				AppSettings.KEY_INCOGNITO_MODE to false,
				"backup_marker" to "restored",
			),
		)
		val backup = AppBackupAgent().createBackupFile(
			context = InstrumentationRegistry.getInstrumentation().targetContext,
			repository = backupRepository,
		)

		settings.upsertAll(
			mapOf(
				AppSettings.KEY_APP_PASSWORD to "device-password",
				AppSettings.KEY_PROXY_LOGIN to "device-login",
				AppSettings.KEY_PROXY_PASSWORD to "device-proxy-password",
				AppSettings.KEY_INCOGNITO_MODE to true,
			),
		)

		backup.inputStream().use { stream ->
			ZipInputStream(stream).use { zip ->
				backupRepository.restoreBackup(zip, setOf(BackupSection.SETTINGS), null)
			}
		}

		val restored = settings.getAllValues()
		assertEquals("device-password", restored[AppSettings.KEY_APP_PASSWORD])
		assertEquals("device-login", restored[AppSettings.KEY_PROXY_LOGIN])
		assertEquals("device-proxy-password", restored[AppSettings.KEY_PROXY_PASSWORD])
		assertEquals(true, restored[AppSettings.KEY_INCOGNITO_MODE])
		assertEquals("restored", restored["backup_marker"])
	}

	@Test
	fun conflictingMangaIdentityCannotOverwriteExistingSeries() = runTest {
		val original = SampleData.manga
		database.getMangaDao().upsert(original.toEntity(), original.tags.map { it.toEntity() })

		val conflicting = original.copy(
			source = MangaSource("conflicting-source"),
			url = "different-series-url",
		)
		var rejected = false
		try {
			database.getMangaDao().upsert(conflicting.toEntity(), conflicting.tags.map { it.toEntity() })
		} catch (_: IllegalStateException) {
			rejected = true
		}
		assertTrue("Conflicting manga identity must be rejected", rejected)

		val stored = database.getMangaDao().find(original.id)
		assertEquals(original.source.name, stored?.manga?.source)
		assertEquals(original.url, stored?.manga?.url)
	}

	@Test
	fun invalidLaterEntryDoesNotPartiallyRestoreEarlierSettings() = runTest {
		settings.upsertAll(mapOf("theme" to "local"))
		val archiveBytes = ByteArrayOutputStream().use { bytes ->
			ZipOutputStream(bytes).use { zip ->
				zip.putNextEntry(ZipEntry(BackupSection.SETTINGS.entryName))
				zip.write("""[{"theme":"backup"}]""".toByteArray())
				zip.closeEntry()
				zip.putNextEntry(ZipEntry(BackupSection.HISTORY.entryName))
				zip.write("not-valid-json".toByteArray())
				zip.closeEntry()
			}
			bytes.toByteArray()
		}

		var rejected = false
		try {
			ZipInputStream(archiveBytes.inputStream()).use { zip ->
				backupRepository.restoreBackup(
					zip,
					setOf(BackupSection.SETTINGS, BackupSection.HISTORY),
					null,
				)
			}
		} catch (_: Exception) {
			rejected = true
		}

		assertTrue("Corrupt archive should be rejected during preflight", rejected)
		assertEquals("local", settings.getAllValues()["theme"])
	}

	@Test
	fun restoreOldBackup() {
		val agent = AppBackupAgent()
		val backup = File.createTempFile("backup_", ".tmp")
		InstrumentationRegistry.getInstrumentation().context.assets
			.open("futon_test.bak", AssetManager.ACCESS_STREAMING)
			.use { input ->
				backup.outputStream().use { output ->
					input.copyTo(output)
				}
			}
		backup.inputStream().use {
			agent.restoreBackupFile(it.fd, backup.length(), backupRepository)
		}
		runTest {
			assertEquals(6, historyRepository.observeAll().first().size)
			assertEquals(2, favouritesRepository.observeCategories().first().size)
			assertEquals(15, favouritesRepository.getAllManga().size)
		}
	}
}
