package com.monz.slimymusic.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.ui.components.IconActionButton
import com.monz.slimymusic.ui.components.SingleLineText
import com.monz.slimymusic.ui.player.MiniPlayer
import com.monz.slimymusic.ui.player.PlayerControls

/** The back and search buttons are only shown when their action is non-null. */
@Composable
fun AppTopBar(title: String, onBack: (() -> Unit)?, onSearch: (() -> Unit)?) {
    TopAppBar(
        title = { SingleLineText(title) },
        navigationIcon = {
            if (onBack != null) {
                IconActionButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onBack)
            }
        },
        actions = {
            if (onSearch != null) {
                IconActionButton(Icons.Rounded.Search, "Search", onSearch)
            }
        },
    )
}

/** The mini player (when a song is loaded) above the navigation bar. */
@Composable
fun AppBottomBar(
    selectedTab: AppTab,
    onTabClick: (AppTab) -> Unit,
    currentSong: Song?,
    isPlaying: Boolean,
    playerControls: PlayerControls,
) {
    Column {
        if (currentSong != null) {
            MiniPlayer(
                song = currentSong,
                isPlaying = isPlaying,
                onClick = playerControls::openSheet,
                onTogglePlayPause = playerControls::togglePlayPause,
            )
        }
        ShortNavigationBar {
            AppTab.entries.forEach { tab ->
                ShortNavigationBarItem(
                    selected = tab == selectedTab,
                    onClick = { onTabClick(tab) },
                    icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                    label = { Text(tab.label) },
                )
            }
        }
    }
}
