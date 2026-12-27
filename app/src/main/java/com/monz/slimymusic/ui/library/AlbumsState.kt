package com.monz.slimymusic.ui.library

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.monz.slimymusic.data.Album
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.ui.search.SearchState

/** Which album is open on the Albums tab, and the tab's search boxes. */
@Stable
class AlbumsState {
    var selectedAlbumId by mutableStateOf<Long?>(null)
        private set
    val gridSearch = SearchState()
    val detailSearch = SearchState()

    /** The search box for whatever is currently on screen. */
    val activeSearch: SearchState
        get() = if (selectedAlbumId != null) detailSearch else gridSearch

    /** The open album's songs in track order, or null when no album is open. */
    fun selectedSongs(albums: List<Album>): List<Song>? {
        val id = selectedAlbumId ?: return null
        return albums.find { it.id == id }?.songsByTrack().orEmpty()
    }

    fun selectedTitle(albums: List<Album>): String? =
        selectedSongs(albums)?.firstOrNull()?.album

    fun select(albumId: Long) {
        selectedAlbumId = albumId
    }

    fun clearSelection() {
        selectedAlbumId = null
    }
}
