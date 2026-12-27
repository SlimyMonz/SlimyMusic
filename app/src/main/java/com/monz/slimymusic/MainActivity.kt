package com.monz.slimymusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monz.slimymusic.ui.SlimyMusicApp
import com.monz.slimymusic.ui.settings.SettingsViewModel
import com.monz.slimymusic.ui.theme.SlimyMusicTheme

/** The app's only activity: applies the theme and shows the UI. */
class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels { SettingsViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val isDark = settings.isDarkTheme()
            LaunchedEffect(isDark) {
                val bars = if (isDark) SystemBarStyle.dark(0) else SystemBarStyle.light(0, 0)
                enableEdgeToEdge(bars, bars)
            }
            SlimyMusicTheme(isDark = isDark, useDynamicColor = settings.useDynamicColor) {
                SlimyMusicApp(settings = settings, settingsViewModel = settingsViewModel)
            }
        }
    }
}
