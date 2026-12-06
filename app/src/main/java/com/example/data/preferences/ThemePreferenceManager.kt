package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "hostel_theme_preferences")

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

class ThemePreferenceManager(private val context: Context) {

    private val themeKey = stringPreferencesKey("app_theme_mode")

    val themeModeFlow: Flow<AppThemeMode> = context.themeDataStore.data.map { prefs ->
        when (prefs[themeKey]) {
            "light" -> AppThemeMode.LIGHT
            "dark" -> AppThemeMode.DARK
            else -> AppThemeMode.SYSTEM
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.themeDataStore.edit { prefs ->
            prefs[themeKey] = when (mode) {
                AppThemeMode.LIGHT -> "light"
                AppThemeMode.DARK -> "dark"
                AppThemeMode.SYSTEM -> "system"
            }
        }
    }
}
