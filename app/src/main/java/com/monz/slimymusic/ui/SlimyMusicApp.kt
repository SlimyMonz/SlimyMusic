@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.monz.slimymusic.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.monz.slimymusic.ui.library.LibraryViewModel
import com.monz.slimymusic.ui.library.rememberLibraryPermissionRequest
import com.monz.slimymusic.ui.player.NowPlayingSheet
import com.monz.slimymusic.ui.player.PlayerViewModel
import com.monz.slimymusic.ui.settings.SettingsUiState
import com.monz.slimymusic.ui.settings.SettingsViewModel

/** The app's frame: top bar, current tab, mini player, navigation bar and player sheet. */
@Composable
fun SlimyMusicApp(
    settings: SettingsUiState,
    settingsViewModel: SettingsViewModel,
    libraryViewModel: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory),
    playerViewModel: PlayerViewModel = viewModel(factory = PlayerViewModel.Factory),
) {
    val library by libraryViewModel.uiState.collectAsStateWithLifecycle()
    val playback by playerViewModel.uiState.collectAsStateWithLifecycle()
    val requestPermission = rememberLibraryPermissionRequest(libraryViewModel)
    var tab by rememberSaveable { mutableStateOf(AppTab.Songs) }

    val albumsState = libraryViewModel.albumsState
    val artistsState = libraryViewModel.artistsState
    val songs = library.allSongs
    val currentSong = remember(songs, playback.currentMediaId) {
        songs.find { it.uri.toString() == playback.currentMediaId }
    }

    // Non-null while an album or artist is opened.
    val detailTitle = when (tab) {
        AppTab.Albums -> albumsState.selectedTitle(library.albums)
        AppTab.Artists -> artistsState.selectedArtist
        else -> null
    }
    // The search box that the top bar's search button opens.
    val activeSearch = when (tab) {
        AppTab.Albums -> albumsState.activeSearch
        AppTab.Artists -> artistsState.activeSearch
        AppTab.Songs -> libraryViewModel.songsSearch
        AppTab.Settings -> null
    }

    fun closeDetail() {
        albumsState.clearSelection()
        artistsState.clearSelection()
    }

    BackHandler(enabled = detailTitle != null, onBack = ::closeDetail)

    Scaffold(
        topBar = {
            AppTopBar(
                title = detailTitle ?: tab.label,
                onBack = if (detailTitle != null) ::closeDetail else null,
                onSearch = activeSearch
                    ?.takeIf { library.hasPermission && songs.isNotEmpty() }
                    ?.let { search -> search::show },
            )
        },
        bottomBar = {
            AppBottomBar(
                selectedTab = tab,
                onTabClick = { clicked ->
                    tab = clicked
                    closeDetail()
                },
                currentSong = currentSong,
                isPlaying = playback.isPlaying,
                playerControls = playerViewModel,
            )
        },
    ) { padding ->
        TabContent(
            tab = tab,
            library = library,
            libraryViewModel = libraryViewModel,
            settings = settings,
            settingsViewModel = settingsViewModel,
            onRequestPermission = requestPermission,
            onSongClick = playerViewModel::play,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        )
    }

    if (currentSong != null && playback.isSheetOpen) {
        NowPlayingSheet(state = playback, controls = playerViewModel, song = currentSong)
    }
}
