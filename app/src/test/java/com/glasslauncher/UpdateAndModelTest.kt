package com.glasslauncher

import com.glasslauncher.data.model.BackupPayload
import com.glasslauncher.data.model.LauncherPrefs
import com.glasslauncher.data.repository.UpdateRepository
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateAndModelTest {

    @Test
    fun versionComparisonWorks() {
        val repo = UpdateRepository("ijk11/GlassLauncher")
        assertTrue(repo.isNewerVersion("v1.1.0", "1.0.0"))
        assertTrue(repo.isNewerVersion("v2.0.0", "1.9.9"))
        assertFalse(repo.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(repo.isNewerVersion("v0.9.5", "1.0.0"))
    }

    @Test
    fun backupJsonRoundTrips() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val original = BackupPayload(
            version = 1,
            prefs = LauncherPrefs(columns = 5, sideMarginDp = 22, amoledDark = true)
        )
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<BackupPayload>(encoded)
        assertEquals(5, decoded.prefs.columns)
        assertEquals(22, decoded.prefs.sideMarginDp)
        assertTrue(decoded.prefs.amoledDark)
    }
}
