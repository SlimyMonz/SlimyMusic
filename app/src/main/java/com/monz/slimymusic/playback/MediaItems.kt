package com.monz.slimymusic.playback

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.monz.slimymusic.data.Song

/** The media ID is the song's URI, which is how the playing item is matched back to a [Song]. */
fun Song.toMediaItem(): MediaItem =
    MediaItem.Builder()
        .setMediaId(uri.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(album)
                .build(),
        )
        .build()
