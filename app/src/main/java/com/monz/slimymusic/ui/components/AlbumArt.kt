package com.monz.slimymusic.ui.components

import android.graphics.Bitmap
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.data.loadArtwork

private const val SIZE_STEP_PX = 64
private const val MAX_SIZE_PX = 2048

/** Rounds up to the next step, so small layout changes don't reload the image. */
private fun roundUpToSizeStep(pixels: Int): Int =
    (((pixels + SIZE_STEP_PX - 1) / SIZE_STEP_PX) * SIZE_STEP_PX)
        .coerceIn(SIZE_STEP_PX, MAX_SIZE_PX)

/** A song's artwork, loaded to fit its on-screen size, with a music note as the placeholder. */
@Composable
fun AlbumArt(song: Song, modifier: Modifier) {
    val context = LocalContext.current
    var targetSize by remember { mutableStateOf<IntSize?>(null) }
    var bitmap by remember(song.uri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(song.uri, targetSize) {
        val size = targetSize ?: return@LaunchedEffect
        val loaded = loadArtwork(context.contentResolver, song.uri, Size(size.width, size.height))
        // Keep the existing bitmap visible while upgrading resolution to avoid flashing.
        if (loaded != null || bitmap == null) {
            bitmap = loaded
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { measured ->
                if (measured.width <= 0 || measured.height <= 0) return@onSizeChanged
                val rounded = IntSize(
                    width = roundUpToSizeStep(measured.width),
                    height = roundUpToSizeStep(measured.height),
                )
                val current = targetSize
                if (current == null || rounded.width > current.width || rounded.height > current.height) {
                    targetSize = rounded
                }
            }
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        val art = bitmap
        if (art != null) {
            Image(
                bitmap = art.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}
