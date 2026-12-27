package com.monz.slimymusic.data

/** The songs that share one MediaStore album ID. [songs] keeps the library's order and is never empty. */
data class Album(
    val id: Long,
    val songs: List<Song>,
) {
    /** The song whose artwork and names represent the album in the grid. */
    val coverSong: Song get() = songs.first()

    /** The songs in track order. */
    fun songsByTrack(): List<Song> = songs.sortedBy { it.track }
}

/** Groups songs into albums, sorted by album name. */
fun groupIntoAlbums(songs: List<Song>): List<Album> =
    songs
        .groupBy { it.albumId }
        .map { (id, albumSongs) -> Album(id, albumSongs) }
        .sortedBy { it.coverSong.album.lowercase() }
