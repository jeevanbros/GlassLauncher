package com.glasslauncher.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.glasslauncher.data.model.BackupPayload
import com.glasslauncher.data.model.LauncherPrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glass_launcher_prefs_v2"
)

class PreferencesRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private object Keys {
        val FULL_STATE = stringPreferencesKey("full_state_json")
    }

    val prefsFlow: Flow<LauncherPrefs> = context.launcherDataStore.data.map { prefs ->
        val raw = prefs[Keys.FULL_STATE]
        if (raw.isNullOrBlank()) {
            LauncherPrefs()
        } else {
            runCatching { json.decodeFromString<LauncherPrefs>(raw) }
                .getOrDefault(LauncherPrefs())
        }
    }

    suspend fun update(transform: (LauncherPrefs) -> LauncherPrefs) {
        context.launcherDataStore.edit { store ->
            val current = store[Keys.FULL_STATE]?.let {
                runCatching { json.decodeFromString<LauncherPrefs>(it) }.getOrNull()
            } ?: LauncherPrefs()
            val updated = transform(current)
            store[Keys.FULL_STATE] = json.encodeToString(updated)
        }
    }

    suspend fun exportBackupJson(): String {
        val current = prefsFlow.first()
        return json.encodeToString(BackupPayload(prefs = current))
    }

    suspend fun importBackupJson(rawJson: String): Result<LauncherPrefs> = runCatching {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        context.launcherDataStore.edit { store ->
            store[Keys.FULL_STATE] = json.encodeToString(payload.prefs)
        }
        payload.prefs
    }

    suspend fun resetLayoutOnly() {
        update {
            it.copy(
                columns = 4,
                rows = 5,
                dockSize = 5,
                sideMarginDp = 18,
                dockWidthFraction = 1f,
                searchWidthFraction = 1f,
                cornerRadiusDp = 26,
                iconSizeDp = 54,
                gridSpacingDp = 8
            )
        }
    }
}
