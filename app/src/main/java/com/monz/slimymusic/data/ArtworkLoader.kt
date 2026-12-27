package com.monz.slimymusic.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.net.Uri
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Returns the artwork thumbnail for a song, or null if it has none, or it can't be read. */
suspend fun loadArtwork(contentResolver: ContentResolver, songUri: Uri, size: Size): Bitmap? =
    withContext(Dispatchers.IO) {
        runCatching { contentResolver.loadThumbnail(songUri, size, null) }.getOrNull()
    }
