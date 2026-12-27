package com.monz.slimymusic.data

import android.content.Context
import androidx.core.content.edit

/** [storedValue] is what gets saved on disk, so existing values must not change. */
enum class ThemeMode(val storedValue: Int, val label: String) {
    System(0, "System"),
    Light(1, "Light"),
    Dark(2, "Dark"),
}

/** Saves and loads the user's settings. */
class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() {
            val stored = prefs.getInt(KEY_THEME_MODE, ThemeMode.System.storedValue)
            return ThemeMode.entries.find { it.storedValue == stored } ?: ThemeMode.Light
        }
        set(value) = prefs.edit { putInt(KEY_THEME_MODE, value.storedValue) }

    var useDynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)
        set(value) = prefs.edit { putBoolean(KEY_DYNAMIC_COLOR, value) }

    private companion object {
        const val KEY_THEME_MODE = "mode"
        const val KEY_DYNAMIC_COLOR = "dynamic"
    }
}
