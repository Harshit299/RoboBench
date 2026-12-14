package com.example.robobench.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "robobench_prefs")

enum class AppMode(val label: String) {
    LEARNING("Learning"),
    ENGINEERING("Engineering")
}

data class UserPreferences(
    val isDarkTheme: Boolean = false,
    val appMode: AppMode = AppMode.LEARNING,
    val ttsSpeed: Float = 1.0f
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme_studio")
        val APP_MODE = stringPreferencesKey("app_mode")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
            appMode = runCatching {
                AppMode.valueOf(prefs[Keys.APP_MODE] ?: AppMode.LEARNING.name)
            }.getOrDefault(AppMode.LEARNING),
            ttsSpeed = prefs[Keys.TTS_SPEED] ?: 1.0f
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = isDark }
    }

    suspend fun setAppMode(mode: AppMode) {
        context.dataStore.edit { it[Keys.APP_MODE] = mode.name }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }
}
