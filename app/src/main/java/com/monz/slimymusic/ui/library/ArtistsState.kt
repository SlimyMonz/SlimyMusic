package com.monz.slimymusic.ui.library

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.monz.slimymusic.data.Artist
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.ui.search.SearchState

/** Which artist is open on the Artists tab, and the tab's search boxes. */
@Stable
class ArtistsState {
    var selectedArtist by mutableStateOf<String?>(null)
        private set
    val listSearch = SearchState()
    val detailSearch = SearchState()

    /** The search box for whatever is currently on screen. */
    val activeSearch: SearchState
        get() = if (selectedArtist != null) detailSearch else listSearch

    /** The open artist's songs, or null when no artist is open. */
    fun selectedSongs(artists: List<Artist>): List<Song>? {
        val selected = selectedArtist ?: return null
        return artists.find { it.name.equals(selected, ignoreCase = true) }?.songs.orEmpty()
    }

    fun select(artist: String) {
        selectedArtist = artist
    }

    fun clearSelection() {
        selectedArtist = null
    }
}
