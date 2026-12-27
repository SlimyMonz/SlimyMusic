@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.monz.slimymusic

import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken

private enum class AppTab(val label: String, val icon: ImageVector) {
    Albums("Albums", Icons.Rounded.Album),
    Artists("Artists", Icons.Rounded.Person),
    Songs("Songs", Icons.Rounded.MusicNote),
    Settings("Settings", Icons.Rounded.Settings),
}

class MainActivity : ComponentActivity() {
    private var player by mutableStateOf<MediaController?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        future.addListener(
            {
                if (!isDestroyed) {
                    player = future.get()
                }
            },
            mainExecutor,
        )

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        setContent {
            val settings = rememberSettingsController(prefs)
            val isDark = settings.isDarkTheme()
            val colorScheme = when {
                settings.dynamic && isDark -> dynamicDarkColorScheme(this)
                settings.dynamic -> dynamicLightColorScheme(this)
                isDark -> darkColorScheme()
                else -> expressiveLightColorScheme()
            }
            LaunchedEffect(isDark) {
                val bars = if (isDark) SystemBarStyle.dark(0) else SystemBarStyle.light(0, 0)
                enableEdgeToEdge(bars, bars)
            }
            MaterialExpressiveTheme(colorScheme = colorScheme) {
                App(player = player, settings = settings)
            }
        }
    }

    override fun onDestroy() {
        player?.release()
        super.onDestroy()
    }
}

@Composable
fun App(player: MediaController?, settings: SettingsController) {
    val library = rememberSongsController()
    val albums = rememberAlbumsController()
    val artists = rememberArtistsController()
    val nowPlaying = rememberNowPlayingController(player)
    var tab by remember { mutableStateOf(AppTab.Songs) }

    val allSongs = library.allSongs
    val currentSong = nowPlaying.currentSong(allSongs)
    val detailTitle = when (tab) {
        AppTab.Albums -> albums.selectedTitle(allSongs)
        AppTab.Artists -> artists.selectedArtist
        else -> null
    }
    val activeSearch = when (tab) {
        AppTab.Albums -> if (albums.selectedAlbumId != null) albums.detailSearch else albums.search
        AppTab.Artists -> if (artists.selectedArtist != null) artists.detailSearch else artists.search
        AppTab.Songs -> library.search
        AppTab.Settings -> null
    }

    fun clearDetail() {
        albums.clearSelection()
        artists.clearSelection()
    }

    BackHandler(enabled = detailTitle != null, onBack = ::clearDetail)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Line(detailTitle ?: tab.label) },
                navigationIcon = {
                    if (detailTitle != null) {
                        Btn(Icons.AutoMirrored.Rounded.ArrowBack, "Back", ::clearDetail)
                    }
                },
                actions = {
                    if (activeSearch != null && library.granted && allSongs.isNotEmpty()) {
                        Btn(Icons.Rounded.Search, "Search", activeSearch::show)
                    }
                },
            )
        },
        bottomBar = {
            Column {
                if (currentSong != null) {
                    MiniPlayer(song = currentSong, controller = nowPlaying)
                }
                ShortNavigationBar {
                    AppTab.entries.forEach { entry ->
                        ShortNavigationBarItem(
                            selected = tab == entry,
                            onClick = {
                                tab = entry
                                clearDetail()
                            },
                            icon = { Icon(imageVector = entry.icon, contentDescription = null) },
                            label = { Text(entry.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        val fill = Modifier
            .fillMaxSize()
            .padding(padding)

        when {
            tab == AppTab.Settings -> SettingsPage(
                controller = settings,
                granted = library.granted,
                songCount = allSongs.size,
                onRescan = library::rescan,
                modifier = fill,
            )
            !library.granted -> Box(fill, Alignment.Center) {
                Button(onClick = library::requestPermission) {
                    Text("Allow access to music")
                }
            }
            library.songs == null -> Box(fill, Alignment.Center) {
                LoadingIndicator()
            }
            allSongs.isEmpty() -> Box(fill, Alignment.Center) {
                Text("Add music to your Music folder, then rescan in Settings")
            }
            tab == AppTab.Albums -> AlbumsPage(
                controller = albums,
                songs = allSongs,
                onSongClick = nowPlaying::play,
                modifier = fill,
            )
            tab == AppTab.Artists -> ArtistsPage(
                controller = artists,
                songs = allSongs,
                onSongClick = nowPlaying::play,
                modifier = fill,
            )
            else -> SongsPage(
                songs = allSongs,
                search = library.search,
                onSongClick = nowPlaying::play,
                modifier = fill,
            )
        }
    }

    if (currentSong != null && player != null) {
        NowPlayingSheet(controller = nowPlaying, song = currentSong)
    }
}

@Composable
private fun MiniPlayer(song: Song, controller: NowPlayingController) {
    Surface(
        tonalElevation = 3.dp,
        shape = MaterialTheme.shapes.large,
        onClick = controller::open,
        modifier = Modifier.padding(8.dp),
    ) {
        SongRow(song = song) {
            val icon = if (controller.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
            Btn(icon = icon, label = "Play or pause", onClick = controller::togglePlayPause)
        }
    }
}
