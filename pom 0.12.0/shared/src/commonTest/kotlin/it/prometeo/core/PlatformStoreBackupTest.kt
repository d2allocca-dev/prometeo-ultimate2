package it.prometeo.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlatformStoreBackupTest {
    @Test
    fun backupRestoresAllowedDataAndRejectsTampering() {
        val previous = PlatformStore.get("assistantName")
        val previousSecret = PlatformStore.get("private.hash")
        try {
            PlatformStore.put("assistantName", "Prometeo Backup Test")
            PlatformStore.put("private.hash", "must-not-be-exported")
            val backup = PlatformStore.exportBackup()
            assertTrue(backup.startsWith("PROMETEO_BACKUP_V1"))
            assertFalse(backup.contains("private.hash"))
            assertFalse(backup.contains("must-not-be-exported"))

            PlatformStore.put("assistantName", "Modified")
            assertTrue(PlatformStore.importBackup(backup))
            assertEquals("Prometeo Backup Test", PlatformStore.get("assistantName"))

            val checksumStart = backup.lastIndexOf("CHECKSUM\\t") + 9
            val changedDigit = if (backup[checksumStart] == '0') '1' else '0'
            val corrupted = backup.substring(0, checksumStart) + changedDigit + backup.substring(checksumStart + 1)
            assertFalse(PlatformStore.importBackup(corrupted))
        } finally {
            if (previous == null) PlatformStore.remove("assistantName") else PlatformStore.put("assistantName", previous)
            if (previousSecret == null) PlatformStore.remove("private.hash") else PlatformStore.put("private.hash", previousSecret)
        }
    }
}
