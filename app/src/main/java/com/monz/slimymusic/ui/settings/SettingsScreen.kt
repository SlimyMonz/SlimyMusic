package com.monz.slimymusic.ui.settings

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.monz.slimymusic.data.ThemeMode

@Composable
fun SettingsScreen(
    settings: SettingsUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    canRescan: Boolean,
    songCount: Int,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Theme", style = MaterialTheme.typography.titleMedium)
        ThemeModeSelector(selected = settings.themeMode, onSelect = onThemeModeChange)
        ListItem(
            supportingContent = { Text("Use colors from your wallpaper") },
            trailingContent = {
                Switch(
                    checked = settings.useDynamicColor,
                    onCheckedChange = onDynamicColorChange,
                )
            },
        ) {
            Text("Dynamic color")
        }
        FilledTonalButton(onClick = onRescan, enabled = canRescan) {
            Text("Rescan Music folder")
        }
        Text("$songCount songs found")
    }
}

@Composable
private fun ThemeModeSelector(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        ThemeMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
            ) {
                Text(mode.label)
            }
        }
    }
}
