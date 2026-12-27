package com.monz.slimymusic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

data class ArtistGroup(
    val name: String,
    val songs: List<Song>,
)

@Stable
class ArtistsController {
    var selectedArtist by mutableStateOf<String?>(null)
        private set
    val search = SearchState()
    val detailSearch = SearchState()

    private var cachedSongs: List<Song>? = null
    private var cachedArtists: List<ArtistGroup> = emptyList()

    fun artists(songs: List<Song>): List<ArtistGroup> {
        if (songs !== cachedSongs) {
            cachedSongs = songs
            val grouped = linkedMapOf<String, Pair<String, MutableList<Song>>>()
            for (song in songs) {
                for (artist in splitArtists(song.albumArtist)) {
                    val key = artist.lowercase()
                    val (_, artistSongs) = grouped.getOrPut(key) { artist to mutableListOf() }
                    artistSongs.add(song)
                }
            }
            cachedArtists = grouped.values
                .map { (name, artistSongs) -> ArtistGroup(name = name, songs = artistSongs) }
                .sortedBy { it.name.lowercase() }
        }
        return cachedArtists
    }

    fun selectedSongs(songs: List<Song>): List<Song>? {
        val selected = selectedArtist ?: return null
        return artists(songs)
            .find { it.name.equals(selected, ignoreCase = true) }
            ?.songs
            .orEmpty()
    }

    fun select(artist: String) {
        selectedArtist = artist
    }

    fun clearSelection() {
        selectedArtist = null
    }
}

@Composable
fun rememberArtistsController(): ArtistsController = remember { ArtistsController() }

@Composable
fun ArtistsPage(
    controller: ArtistsController,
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
    val filteredArtists = controller.artists(songs).filter { group ->
        query.isEmpty() || group.name.contains(query, ignoreCase = true)
    }

    SearchablePage(
        search = controller.search,
        placeholder = "Search artists",
        modifier = modifier,
    ) { contentModifier ->
        if (filteredArtists.isEmpty() && query.isNotEmpty()) {
            Box(contentModifier, Alignment.Center) {
                Text("No artists found for \"$query\"")
            }
        } else {
            LazyColumn(contentModifier) {
                items(filteredArtists) { group ->
                    ListItem(
                        onClick = { controller.select(group.name) },
                        supportingContent = { Text("Songs: ${group.songs.size}") },
                        leadingContent = { Icon(imageVector = Icons.Rounded.Person, contentDescription = null) },
                    ) {
                        Line(group.name)
                    }
                }
            }
        }
    }
}
