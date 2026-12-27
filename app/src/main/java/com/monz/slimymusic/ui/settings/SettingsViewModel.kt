package com.monz.slimymusic.ui.settings

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.monz.slimymusic.data.SettingsRepository
import com.monz.slimymusic.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val themeMode: ThemeMode,
    val useDynamicColor: Boolean,
) {
    @Composable
    fun isDarkTheme(): Boolean = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
}

/** The current settings. Changes are saved immediately. */
class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    private val mutableUiState = MutableStateFlow(
        SettingsUiState(repository.themeMode, repository.useDynamicColor),
    )
    val uiState: StateFlow<SettingsUiState> = mutableUiState.asStateFlow()

    fun updateThemeMode(mode: ThemeMode) {
        repository.themeMode = mode
        mutableUiState.update { it.copy(themeMode = mode) }
    }

    fun updateUseDynamicColor(enabled: Boolean) {
        repository.useDynamicColor = enabled
        mutableUiState.update { it.copy(useDynamicColor = enabled) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                SettingsViewModel(SettingsRepository(checkNotNull(this[APPLICATION_KEY])))
            }
        }
    }
}
