package com.yana.echo.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "echo_settings")
private val themeModeKey = stringPreferencesKey("theme_mode")

enum class ThemeMode(internal val storedValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark")
}

class ThemePreferences(context: Context) {
    private val store = context.applicationContext.settingsDataStore

    val themeMode: Flow<ThemeMode> = store.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            val storedValue = preferences[themeModeKey]
            ThemeMode.entries.find { it.storedValue == storedValue } ?: ThemeMode.SYSTEM
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[themeModeKey] = mode.storedValue }
    }
}
