package com.monz.slimymusic.data

import android.content.ContentResolver
import android.content.ContentUris
import android.database.Cursor
import android.provider.MediaStore.Audio.Media
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads songs from the device's MediaStore. */
class SongRepository(private val contentResolver: ContentResolver) {

    /** Loads all audio files under the shared Music folder, including subfolders, sorted by title. */
    suspend fun loadSongs(): List<Song> = withContext(Dispatchers.IO) {
        contentResolver.query(
            Media.EXTERNAL_CONTENT_URI,
            PROJECTION,
            "${Media.RELATIVE_PATH} LIKE ?",
            arrayOf("Music/%"),
            "${Media.TITLE} COLLATE NOCASE",
        )?.use { cursor -> cursor.readSongs() }.orEmpty()
    }

    private fun Cursor.readSongs(): List<Song> = buildList {
        val idColumn = getColumnIndexOrThrow(Media._ID)
        val titleColumn = getColumnIndexOrThrow(Media.TITLE)
        val artistColumn = getColumnIndexOrThrow(Media.ARTIST)
        val albumArtistColumn = getColumnIndexOrThrow(Media.ALBUM_ARTIST)
        val albumColumn = getColumnIndexOrThrow(Media.ALBUM)
        val albumIdColumn = getColumnIndexOrThrow(Media.ALBUM_ID)
        val trackColumn = getColumnIndexOrThrow(Media.TRACK)

        while (moveToNext()) {
            val artist = getString(artistColumn) ?: UNKNOWN_ARTIST
            val albumArtist = getString(albumArtistColumn)?.takeIf { it.isNotBlank() } ?: artist
            add(
                Song(
                    uri = ContentUris.withAppendedId(Media.EXTERNAL_CONTENT_URI, getLong(idColumn)),
                    title = getString(titleColumn) ?: "Unknown title",
                    artist = artist,
                    albumArtist = albumArtist,
                    album = getString(albumColumn) ?: "Unknown album",
                    albumId = getLong(albumIdColumn),
                    track = getInt(trackColumn),
                ),
            )
        }
    }

    private companion object {
        val PROJECTION = arrayOf(
            Media._ID,
            Media.TITLE,
            Media.ARTIST,
            Media.ALBUM_ARTIST,
            Media.ALBUM,
            Media.ALBUM_ID,
            Media.TRACK,
        )
    }
}
