package com.monz.slimymusic.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.monz.slimymusic.ui.components.IconActionButton

/** Shuffle, previous, play/pause, next and repeat. */
@Composable
fun PlaybackControls(state: PlayerUiState, controls: PlayerControls) {
    val repeatMode = state.repeatMode
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconToggleButton(
            checked = state.shuffleEnabled,
            onCheckedChange = controls::setShuffle,
        ) {
            Icon(imageVector = Icons.Rounded.Shuffle, contentDescription = "Shuffle")
        }
        IconActionButton(Icons.Rounded.SkipPrevious, "Previous", controls::skipPrevious)
        FilledIconButton(
            onClick = controls::togglePlayPause,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(80.dp),
        ) {
            Icon(
                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = "Play or pause",
                modifier = Modifier.size(40.dp),
            )
        }
        IconActionButton(Icons.Rounded.SkipNext, "Next", controls::skipNext)
        IconToggleButton(
            checked = repeatMode != Player.REPEAT_MODE_OFF,
            onCheckedChange = { controls.cycleRepeat() },
        ) {
            val repeatIcon = if (repeatMode == Player.REPEAT_MODE_ONE) {
                Icons.Rounded.RepeatOne
            } else {
                Icons.Rounded.Repeat
            }
            Icon(imageVector = repeatIcon, contentDescription = "Repeat")
        }
    }
}
