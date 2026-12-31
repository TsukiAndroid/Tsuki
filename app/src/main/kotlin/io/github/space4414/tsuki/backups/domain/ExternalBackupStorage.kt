package io.github.space4414.tsuki.backups.domain

import android.content.Context
import android.net.Uri
import androidx.annotation.CheckResult
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.util.ext.printStackTraceDebug
import org.koitharu.kotatsu.parsers.util.runCatchingCancellable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import okio.buffer
import okio.sink
import okio.source
import org.jetbrains.annotations.Blocking
import java.io.File
import javax.inject.Inject

class ExternalBackupStorage @Inject constructor(
	@ApplicationContext private val context: Context,
	private val settings: AppSettings,
) {

	suspend fun list(): List<BackupFile> = runInterruptible(Dispatchers.IO) {
		getRootOrThrow().listFiles().mapNotNull { document ->
			if (!document.isFile || !document.canRead()) {
				return@mapNotNull null
			}
			val fileName = document.name ?: return@mapNotNull null
			// Ignore interrupted uploads and unrelated files. Only completed Tsuki
			// backups are eligible for restore and retention cleanup.
			if (!fileName.endsWith(BACKUP_EXTENSION, ignoreCase = true)) {
				return@mapNotNull null
			}
			val dateTime = BackupUtils.parseBackupDateTime(fileName)
				?: return@mapNotNull null
			BackupFile(uri = document.uri, dateTime = dateTime)
		}.sortedDescending()
	}

	suspend fun listOrNull() = runCatchingCancellable {
		list()
	}.onFailure { e ->
		e.printStackTraceDebug("ExternalBackupStorage::listOrNull")
	}.getOrNull()

	suspend fun put(file: File): Uri = runInterruptible(Dispatchers.IO) {
		val root = getRootOrThrow()
		// Write to a temporary document first. Cloud document providers may fail
		// midway through a transfer; a partial file must never look restorable.
		val temporary = checkNotNull(
			root.createFile("application/octet-stream", "${file.name}.partial"),
		) {
			"Cannot create temporary backup file"
		}
		try {
			val output = checkNotNull(context.contentResolver.openOutputStream(temporary.uri, "wt")) {
				"Cannot open temporary backup file"
			}
			output.sink().use { sink ->
				file.source().buffer().use { source ->
					source.readAll(sink)
				}
			}
			check(temporary.renameTo(file.name)) {
				"Backup was written but the document provider could not finalize its filename"
			}
			temporary.uri
		} catch (error: Throwable) {
			temporary.delete()
			throw error
		}
	}

	@CheckResult
	suspend fun delete(victim: BackupFile) = runInterruptible(Dispatchers.IO) {
		val df = DocumentFile.fromSingleUri(context, victim.uri)
		df != null && df.delete()
	}

	suspend fun getLastBackupDate() = listOrNull()?.maxOfOrNull { it.dateTime }

	suspend fun trim(maxCount: Int): Boolean {
		if (maxCount == Int.MAX_VALUE) {
			return false
		}
		val list = listOrNull()
		if (list == null || list.size <= maxCount) {
			return false
		}
		var result = false
		for (i in maxCount until list.size) {
			if (delete(list[i])) {
				result = true
			}
		}
		return result
	}

	@Blocking
	private fun getRootOrThrow(): DocumentFile {
		val uri = checkNotNull(settings.periodicalBackupDirectory) {
			"Backup directory is not specified"
		}
		val root = DocumentFile.fromTreeUri(context, uri)
		return checkNotNull(root) { "Cannot obtain DocumentFile from $uri" }
	}

	private companion object {
		const val BACKUP_EXTENSION = ".bk.zip"
	}
}
