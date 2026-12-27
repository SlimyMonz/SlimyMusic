package com.monz.slimymusic

import android.content.SharedPreferences
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.edit

private const val KEY_THEME_MODE = "mode"
private const val KEY_DYNAMIC_COLOR = "dynamic"

private const val THEME_SYSTEM = 0
private const val THEME_DARK = 2

private val THEME_LABELS = listOf("System", "Light", "Dark")

@Stable
class SettingsController(private val prefs: SharedPreferences) {
    var mode by mutableIntStateOf(prefs.getInt(KEY_THEME_MODE, THEME_SYSTEM))
        private set
    var dynamic by mutableStateOf(prefs.getBoolean(KEY_DYNAMIC_COLOR, true))
        private set

    fun updateMode(value: Int) {
        mode = value
        prefs.edit { putInt(KEY_THEME_MODE, value) }
    }

    fun updateDynamic(value: Boolean) {
        dynamic = value
        prefs.edit { putBoolean(KEY_DYNAMIC_COLOR, value) }
    }

    @Composable
    fun isDarkTheme(): Boolean = if (mode == THEME_SYSTEM) isSystemInDarkTheme() else mode == THEME_DARK
}

@Composable
fun rememberSettingsController(prefs: SharedPreferences): SettingsController =
    remember(prefs) { SettingsController(prefs) }

@Composable
fun SettingsPage(
    controller: SettingsController,
    granted: Boolean,
    songCount: Int,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Theme", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            THEME_LABELS.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = controller.mode == index,
                    onClick = { controller.updateMode(index) },
                    shape = SegmentedButtonDefaults.itemShape(index, THEME_LABELS.size),
                ) {
                    Text(label)
                }
            }
        }
        ListItem(
            supportingContent = { Text("Use colors from your wallpaper") },
            trailingContent = {
                Switch(
                    checked = controller.dynamic,
                    onCheckedChange = controller::updateDynamic,
                )
            },
        ) {
            Text("Dynamic color")
        }
        FilledTonalButton(onClick = onRescan, enabled = granted) {
            Text("Rescan Music folder")
        }
        Text("$songCount songs found")
    }
}
