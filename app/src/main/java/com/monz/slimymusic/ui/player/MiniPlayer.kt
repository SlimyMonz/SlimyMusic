package com.monz.slimymusic.ui.player

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.ui.components.IconActionButton
import com.monz.slimymusic.ui.components.SongRow

/** The current song above the navigation bar. Tapping it opens the player sheet. */
@Composable
fun MiniPlayer(
    song: Song,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
) {
    Surface(
        tonalElevation = 3.dp,
        shape = MaterialTheme.shapes.large,
        onClick = onClick,
        modifier = Modifier.padding(8.dp),
    ) {
        SongRow(song = song) {
            val icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
            IconActionButton(icon = icon, label = "Play or pause", onClick = onTogglePlayPause)
        }
    }
}
