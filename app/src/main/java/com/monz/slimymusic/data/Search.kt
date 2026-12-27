package com.monz.slimymusic.data

// Case-insensitive search rules for each library tab. A blank query matches everything.

fun searchSongs(songs: List<Song>, query: String): List<Song> =
    songs.filter { song -> matches(query, song.title, song.artist, song.album, song.albumArtist) }

fun searchAlbums(albums: List<Album>, query: String): List<Album> =
    albums.filter { album ->
        val song = album.coverSong
        matches(query, song.album, song.artist, song.albumArtist)
    }

fun searchArtists(artists: List<Artist>, query: String): List<Artist> =
    artists.filter { artist -> matches(query, artist.name) }

private fun matches(query: String, vararg fields: String): Boolean =
    query.isBlank() || fields.any { it.contains(query.trim(), ignoreCase = true) }
