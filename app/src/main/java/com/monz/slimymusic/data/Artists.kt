package com.monz.slimymusic.data

/** An artist and every song credited to them through the album artist tag. */
data class Artist(
    val name: String,
    val songs: List<Song>,
)

/**
 * Groups songs by album artist, sorted by name. A song with several artists appears under each.
 * Names that differ only by case are merged, keeping the first spelling found.
 */
fun groupIntoArtists(songs: List<Song>): List<Artist> {
    val artistsByKey = linkedMapOf<String, Pair<String, MutableList<Song>>>()
    for (song in songs) {
        for (name in splitArtists(song.albumArtist)) {
            val [_, artistSongs] = artistsByKey.getOrPut(name.lowercase()) { name to mutableListOf() }
            artistSongs.add(song)
        }
    }
    return artistsByKey.values
        .map { [name, artistSongs] -> Artist(name, artistSongs) }
        .sortedBy { it.name.lowercase() }
}
