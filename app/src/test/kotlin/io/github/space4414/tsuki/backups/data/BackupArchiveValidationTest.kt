package io.github.space4414.tsuki.backups.data

import org.junit.Assert.assertThrows
import org.junit.Test

class BackupArchiveValidationTest {

    @Test
    fun acceptsDistinctSafeEntries() {
        val seen = mutableSetOf<String>()
        validateBackupEntryName("history", false, seen)
        validateBackupEntryName("statistics", false, seen)
    }

    @Test
    fun rejectsDuplicateEntriesIgnoringCase() {
        val seen = mutableSetOf<String>()
        validateBackupEntryName("history", false, seen)
        assertThrows(IllegalArgumentException::class.java) {
            validateBackupEntryName("HISTORY", false, seen)
        }
    }

    @Test
    fun rejectsTraversalAndAbsolutePaths() {
        assertThrows(IllegalArgumentException::class.java) {
            validateBackupEntryName("../history", false, mutableSetOf())
        }
        assertThrows(IllegalArgumentException::class.java) {
            validateBackupEntryName("/history", false, mutableSetOf())
        }
    }

    @Test
    fun rejectsDirectoryEntries() {
        assertThrows(IllegalArgumentException::class.java) {
            validateBackupEntryName("history/", true, mutableSetOf())
        }
    }
}
