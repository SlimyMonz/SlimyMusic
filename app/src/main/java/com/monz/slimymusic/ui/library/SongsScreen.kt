package com.monz.slimymusic.ui.library

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.data.searchSongs
import com.monz.slimymusic.ui.components.CenteredMessage
import com.monz.slimymusic.ui.components.SongRow
import com.monz.slimymusic.ui.search.SearchState
import com.monz.slimymusic.ui.search.SearchablePage

/** A searchable song list. Also used for the songs of one album or artist. */
@Composable
fun SongsScreen(
    songs: List<Song>,
    search: SearchState,
    onSongClick: (songs: List<Song>, index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val query = search.query.trim()
    val results = searchSongs(songs, query)

    SearchablePage(
        search = search,
        placeholder = "Search songs",
        modifier = modifier,
    ) { contentModifier ->
        if (results.isEmpty() && query.isNotEmpty()) {
            CenteredMessage("No songs found for \"$query\"", contentModifier)
        } else {
            LazyColumn(contentModifier) {
                itemsIndexed(results) { index, song ->
                    SongRow(
                        song = song,
                        onClick = { onSongClick(results, index) },
                    )
                }
            }
        }
    }
}
