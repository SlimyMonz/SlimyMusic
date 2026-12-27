package com.monz.slimymusic.data

import android.net.Uri

/** One audio file in the user's library. */
data class Song(
    val uri: Uri,
    val title: String,
    val artist: String,
    val albumArtist: String,
    val album: String,
    val albumId: Long,
    val track: Int,
)
