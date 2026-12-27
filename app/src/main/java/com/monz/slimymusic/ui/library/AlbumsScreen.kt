package com.monz.slimymusic.ui.library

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.monz.slimymusic.data.Album
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.data.searchAlbums
import com.monz.slimymusic.ui.components.AlbumArt
import com.monz.slimymusic.ui.components.CenteredMessage
import com.monz.slimymusic.ui.components.SingleLineText
import com.monz.slimymusic.ui.search.SearchablePage

/** The album grid, or the open album's songs. */
@Composable
fun AlbumsScreen(
    albums: List<Album>,
    state: AlbumsState,
    onSongClick: (songs: List<Song>, index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedSongs = state.selectedSongs(albums)
    if (selectedSongs != null) {
        SongsScreen(
            songs = selectedSongs,
            search = state.detailSearch,
            onSongClick = onSongClick,
            modifier = modifier,
        )
        return
    }

    val query = state.gridSearch.query.trim()
    val results = searchAlbums(albums, query)

    SearchablePage(
        search = state.gridSearch,
        placeholder = "Search albums",
        modifier = modifier,
    ) { contentModifier ->
        if (results.isEmpty() && query.isNotEmpty()) {
            CenteredMessage("No albums found for \"$query\"", contentModifier)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                modifier = contentModifier,
                contentPadding = PaddingValues(8.dp),
            ) {
                items(results) { album ->
                    AlbumCard(album = album, onClick = { state.select(album.id) })
                }
            }
        }
    }
}

@Composable
private fun AlbumCard(album: Album, onClick: () -> Unit) {
    val song = album.coverSong
    Card(
        onClick = onClick,
        modifier = Modifier.padding(8.dp),
    ) {
        AlbumArt(
            song = song,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        Column(Modifier.padding(12.dp)) {
            SingleLineText(song.album)
            SingleLineText(song.artist, MaterialTheme.typography.bodySmall)
        }
    }
}
