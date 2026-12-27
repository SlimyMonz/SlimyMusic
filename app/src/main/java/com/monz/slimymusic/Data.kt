package com.monz.slimymusic

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore.Audio.Media
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures

data class Song(
    val uri: Uri,
    val title: String,
    val artist: String,
    val albumArtist: String,
    val album: String,
    val albumId: Long,
    val track: Int,
)

private val ARTIST_SEPARATOR = Regex(
    """\u0000|\s*;\s*|\s+/\s+|\s+(?:feat\.?|ft\.?|featuring)\s+""",
    RegexOption.IGNORE_CASE,
)

/**
 * Splits a raw metadata artist string into individual artist names using common
 * MusicBrainz Picard conventions (null byte, semicolon, spaced slash for ID3v2.3,
 * and featuring join phrases) without splitting names like "AC/DC" or "Simon & Garfunkel".
 */
fun splitArtists(raw: String): List<String> =
    raw.split(ARTIST_SEPARATOR)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
        .ifEmpty { listOf(raw.trim().ifEmpty { "Unknown artist" }) }

/** Loads all audio files under the shared Music folder, including subfolders. */
fun loadSongs(context: Context): List<Song> = buildList {
    val projection = arrayOf(
        Media._ID,
        Media.TITLE,
        Media.ARTIST,
        Media.ALBUM_ARTIST,
        Media.ALBUM,
        Media.ALBUM_ID,
        Media.TRACK,
    )
    context.contentResolver.query(
        Media.EXTERNAL_CONTENT_URI,
        projection,
        "${Media.RELATIVE_PATH} LIKE ?",
        arrayOf("Music/%"),
        "${Media.TITLE} COLLATE NOCASE",
    )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(Media._ID)
        val titleCol = cursor.getColumnIndexOrThrow(Media.TITLE)
        val artistCol = cursor.getColumnIndexOrThrow(Media.ARTIST)
        val albumArtistCol = cursor.getColumnIndexOrThrow(Media.ALBUM_ARTIST)
        val albumCol = cursor.getColumnIndexOrThrow(Media.ALBUM)
        val albumIdCol = cursor.getColumnIndexOrThrow(Media.ALBUM_ID)
        val trackCol = cursor.getColumnIndexOrThrow(Media.TRACK)

        while (cursor.moveToNext()) {
            val artist = cursor.getString(artistCol) ?: "Unknown artist"
            val albumArtist = cursor.getString(albumArtistCol)?.takeIf { it.isNotBlank() } ?: artist
            add(
                Song(
                    uri = ContentUris.withAppendedId(Media.EXTERNAL_CONTENT_URI, cursor.getLong(idCol)),
                    title = cursor.getString(titleCol) ?: "Unknown title",
                    artist = artist,
                    albumArtist = albumArtist,
                    album = cursor.getString(albumCol) ?: "Unknown album",
                    albumId = cursor.getLong(albumIdCol),
                    track = cursor.getInt(trackCol),
                ),
            )
        }
    }
}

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

class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
        val callback = object : MediaSession.Callback {
            override fun onAddMediaItems(
                mediaSession: MediaSession,
                controller: MediaSession.ControllerInfo,
                mediaItems: List<MediaItem>,
            ) = Futures.immediateFuture(
                mediaItems.map { item -> item.buildUpon().setUri(item.mediaId).build() }.toMutableList(),
            )
        }
        session = MediaSession.Builder(this, player)
            .setCallback(callback)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }
}
