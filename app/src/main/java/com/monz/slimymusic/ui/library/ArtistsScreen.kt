package com.monz.slimymusic.ui.library

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.monz.slimymusic.data.Artist
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.data.searchArtists
import com.monz.slimymusic.ui.components.CenteredMessage
import com.monz.slimymusic.ui.components.SingleLineText
import com.monz.slimymusic.ui.search.SearchablePage

/** The artist list, or the open artist's songs. */
@Composable
fun ArtistsScreen(
    artists: List<Artist>,
    state: ArtistsState,
    onSongClick: (songs: List<Song>, index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedSongs = state.selectedSongs(artists)
    if (selectedSongs != null) {
        SongsScreen(
            songs = selectedSongs,
            search = state.detailSearch,
            onSongClick = onSongClick,
            modifier = modifier,
        )
        return
    }

    val query = state.listSearch.query.trim()
    val results = searchArtists(artists, query)

    SearchablePage(
        search = state.listSearch,
        placeholder = "Search artists",
        modifier = modifier,
    ) { contentModifier ->
        if (results.isEmpty() && query.isNotEmpty()) {
            CenteredMessage("No artists found for \"$query\"", contentModifier)
        } else {
            LazyColumn(contentModifier) {
                items(results) { artist ->
                    ArtistRow(artist = artist, onClick = { state.select(artist.name) })
                }
            }
        }
    }
}

@Composable
private fun ArtistRow(artist: Artist, onClick: () -> Unit) {
    ListItem(
        onClick = onClick,
        supportingContent = { Text("Songs: ${artist.songs.size}") },
        leadingContent = { Icon(imageVector = Icons.Rounded.Person, contentDescription = null) },
    ) {
        SingleLineText(artist.name)
    }
}
