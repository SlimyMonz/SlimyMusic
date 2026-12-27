@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.monz.slimymusic.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.ui.components.CenteredMessage
import com.monz.slimymusic.ui.library.AlbumsScreen
import com.monz.slimymusic.ui.library.ArtistsScreen
import com.monz.slimymusic.ui.library.LibraryUiState
import com.monz.slimymusic.ui.library.LibraryViewModel
import com.monz.slimymusic.ui.library.SongsScreen
import com.monz.slimymusic.ui.settings.SettingsScreen
import com.monz.slimymusic.ui.settings.SettingsUiState
import com.monz.slimymusic.ui.settings.SettingsViewModel

/**
 * The area between the top and bottom bars. Settings are always available; the library tabs first
 * need permission, a finished scan and at least one song.
 */
@Composable
fun TabContent(
    tab: AppTab,
    library: LibraryUiState,
    libraryViewModel: LibraryViewModel,
    settings: SettingsUiState,
    settingsViewModel: SettingsViewModel,
    onRequestPermission: () -> Unit,
    onSongClick: (songs: List<Song>, index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val songs = library.allSongs
    when {
        tab == AppTab.Settings -> SettingsScreen(
            settings = settings,
            onThemeModeChange = settingsViewModel::updateThemeMode,
            onDynamicColorChange = settingsViewModel::updateUseDynamicColor,
            canRescan = library.hasPermission,
            songCount = songs.size,
            onRescan = libraryViewModel::rescan,
            modifier = modifier,
        )
        !library.hasPermission -> Box(modifier, Alignment.Center) {
            Button(onClick = onRequestPermission) {
                Text("Allow access to music")
            }
        }
        library.songs == null -> Box(modifier, Alignment.Center) {
            LoadingIndicator()
        }
        songs.isEmpty() -> CenteredMessage(
            "Add music to your Music folder, then rescan in Settings",
            modifier,
        )
        tab == AppTab.Albums -> AlbumsScreen(
            albums = library.albums,
            state = libraryViewModel.albumsState,
            onSongClick = onSongClick,
            modifier = modifier,
        )
        tab == AppTab.Artists -> ArtistsScreen(
            artists = library.artists,
            state = libraryViewModel.artistsState,
            onSongClick = onSongClick,
            modifier = modifier,
        )
        else -> SongsScreen(
            songs = songs,
            search = libraryViewModel.songsSearch,
            onSongClick = onSongClick,
            modifier = modifier,
        )
    }
}
