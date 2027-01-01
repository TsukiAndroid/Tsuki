package io.github.space4414.tsuki.backups.data

import io.github.space4414.tsuki.core.prefs.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupSettingsRestoreTest {

    @Test
    fun mergeRestoredSettingsPreservesDeviceLocalValues() {
        val restored = mapOf(
            AppSettings.KEY_APP_PASSWORD to "backup-password",
            AppSettings.KEY_PROXY_LOGIN to "backup-login",
            AppSettings.KEY_PROXY_PASSWORD to "backup-proxy-password",
            AppSettings.KEY_INCOGNITO_MODE to false,
            "theme" to "dark",
        )
        val local = mapOf(
            AppSettings.KEY_APP_PASSWORD to "device-password",
            AppSettings.KEY_PROXY_LOGIN to "device-login",
            AppSettings.KEY_PROXY_PASSWORD to "device-proxy-password",
            AppSettings.KEY_INCOGNITO_MODE to true,
            "theme" to "light",
        )

        val merged = mergeRestoredSettings(restored, local)

        assertEquals("device-password", merged[AppSettings.KEY_APP_PASSWORD])
        assertEquals("device-login", merged[AppSettings.KEY_PROXY_LOGIN])
        assertEquals("device-proxy-password", merged[AppSettings.KEY_PROXY_PASSWORD])
        assertEquals(true, merged[AppSettings.KEY_INCOGNITO_MODE])
        assertEquals("dark", merged["theme"])
    }
}
