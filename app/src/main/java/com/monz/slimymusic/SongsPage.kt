package com.monz.slimymusic

import android.Manifest.permission.READ_MEDIA_AUDIO
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Stable
class SongsController(initialGranted: Boolean) {
    var granted by mutableStateOf(initialGranted)
        internal set
    var songs by mutableStateOf<List<Song>?>(null)
        internal set
    internal var scanTrigger by mutableIntStateOf(0)
        private set
    internal var launchPermissionRequest: () -> Unit = {}
    val search = SearchState()

    val allSongs: List<Song> get() = songs.orEmpty()

    fun requestPermission() {
        launchPermissionRequest()
    }

    fun rescan() {
        scanTrigger++
    }
}

@Composable
fun rememberSongsController(): SongsController {
    val context = LocalContext.current
    val controller = remember {
        SongsController(
            initialGranted = context.checkSelfPermission(READ_MEDIA_AUDIO) == PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(RequestPermission()) { isGranted ->
        controller.granted = isGranted
    }
    controller.launchPermissionRequest = { permissionLauncher.launch(READ_MEDIA_AUDIO) }

    LaunchedEffect(Unit) {
        if (!controller.granted) {
            permissionLauncher.launch(READ_MEDIA_AUDIO)
        }
    }
    LaunchedEffect(controller.granted, controller.scanTrigger) {
        if (controller.granted) {
            controller.songs = withContext(Dispatchers.IO) { loadSongs(context) }
        }
    }
    return controller
}

@Composable
fun SongsPage(
    songs: List<Song>,
    search: SearchState,
    onSongClick: (songs: List<Song>, index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val query = search.query.trim()
    val filteredSongs = if (query.isEmpty()) {
        songs
    } else {
        songs.filter { song ->
            song.title.contains(query, ignoreCase = true) ||
                song.artist.contains(query, ignoreCase = true) ||
                song.album.contains(query, ignoreCase = true) ||
                song.albumArtist.contains(query, ignoreCase = true)
        }
    }

    SearchablePage(
        search = search,
        placeholder = "Search songs",
        modifier = modifier,
    ) { contentModifier ->
        if (filteredSongs.isEmpty() && query.isNotEmpty()) {
            Box(contentModifier, Alignment.Center) {
                Text("No songs found for \"$query\"")
            }
        } else {
            LazyColumn(contentModifier) {
                itemsIndexed(filteredSongs) { index, song ->
                    SongRow(
                        song = song,
                        onClick = { onSongClick(filteredSongs, index) },
                    )
                }
            }
        }
    }
}
