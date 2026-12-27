package com.monz.slimymusic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Stable
class AlbumsController {
    var selectedAlbumId by mutableStateOf<Long?>(null)
        private set
    val search = SearchState()
    val detailSearch = SearchState()

    private var cachedSongs: List<Song>? = null
    private var cachedAlbums: List<List<Song>> = emptyList()

    fun albums(songs: List<Song>): List<List<Song>> {
        if (songs !== cachedSongs) {
            cachedSongs = songs
            cachedAlbums = songs
                .groupBy { it.albumId }
                .values
                .sortedBy { it.first().album.lowercase() }
        }
        return cachedAlbums
    }

    fun selectedSongs(songs: List<Song>): List<Song>? {
        val id = selectedAlbumId ?: return null
        return songs
            .filter { it.albumId == id }
            .sortedBy { it.track }
    }

    fun selectedTitle(songs: List<Song>): String? =
        selectedSongs(songs)?.firstOrNull()?.album

    fun select(albumId: Long) {
        selectedAlbumId = albumId
    }

    fun clearSelection() {
        selectedAlbumId = null
    }
}

@Composable
fun rememberAlbumsController(): AlbumsController = remember { AlbumsController() }

@Composable
fun AlbumsPage(
    controller: AlbumsController,
    songs: List<Song>,
    onSongClick: (songs: List<Song>, index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val detail = controller.selectedSongs(songs)
    if (detail != null) {
        SongsPage(
            songs = detail,
            search = controller.detailSearch,
            onSongClick = onSongClick,
            modifier = modifier,
        )
        return
    }

    val query = controller.search.query.trim()
    val filteredAlbums = controller.albums(songs).filter { album ->
        if (query.isEmpty()) return@filter true
        val firstSong = album.first()
        firstSong.album.contains(query, ignoreCase = true) ||
            firstSong.artist.contains(query, ignoreCase = true) ||
            firstSong.albumArtist.contains(query, ignoreCase = true)
    }

    SearchablePage(
        search = controller.search,
        placeholder = "Search albums",
        modifier = modifier,
    ) { contentModifier ->
        if (filteredAlbums.isEmpty() && query.isNotEmpty()) {
            Box(contentModifier, Alignment.Center) {
                Text("No albums found for \"$query\"")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                modifier = contentModifier,
                contentPadding = PaddingValues(8.dp),
            ) {
                items(filteredAlbums) { album ->
                    val firstSong = album.first()
                    Card(
                        onClick = { controller.select(firstSong.albumId) },
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Art(
                            song = firstSong,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                        )
                        Column(Modifier.padding(12.dp)) {
                            Line(firstSong.album)
                            Line(firstSong.artist, MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
