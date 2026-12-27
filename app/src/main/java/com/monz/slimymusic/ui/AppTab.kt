package com.monz.slimymusic.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** The destinations in the bottom navigation bar, in display order. */
enum class AppTab(val label: String, val icon: ImageVector) {
    Albums("Albums", Icons.Rounded.Album),
    Artists("Artists", Icons.Rounded.Person),
    Songs("Songs", Icons.Rounded.MusicNote),
    Settings("Settings", Icons.Rounded.Settings),
}
