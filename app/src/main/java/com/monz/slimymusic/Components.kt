package com.monz.slimymusic

import android.graphics.Bitmap
import android.util.Size
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Stable
class SearchState {
    var query by mutableStateOf("")
    private var manuallyShown by mutableStateOf(false)
    internal var focusTrigger by mutableIntStateOf(0)
        private set

    val isVisible: Boolean
        get() = manuallyShown || query.isNotEmpty()

    fun show() {
        val wasHidden = !isVisible
        manuallyShown = true
        if (wasHidden) {
            focusTrigger++
        }
    }

    fun clear() {
        query = ""
        manuallyShown = false
    }
}

private val PULL_TO_SEARCH_THRESHOLD = 24.dp

@Composable
fun SearchablePage(
    search: SearchState,
    placeholder: String,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    val thresholdPx = with(LocalDensity.current) { PULL_TO_SEARCH_THRESHOLD.toPx() }
    val nestedScrollConnection = remember(search, thresholdPx) {
        var pulledDistance = 0f
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (available.y > 0f) {
                        pulledDistance += available.y
                        if (pulledDistance >= thresholdPx) {
                            search.show()
                            pulledDistance = 0f
                        }
                    } else if (consumed.y < 0f || available.y < 0f) {
                        pulledDistance = 0f
                    }
                }
                return super.onPostScroll(consumed, available, source)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                pulledDistance = 0f
                return Velocity.Zero
            }
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(search.focusTrigger) {
        if (search.focusTrigger > 0 && search.isVisible) {
            focusRequester.requestFocus()
        }
    }

    Column(modifier = modifier.nestedScroll(nestedScrollConnection)) {
        AnimatedVisibility(visible = search.isVisible) {
            OutlinedTextField(
                value = search.query,
                onValueChange = { search.query = it },
                placeholder = { Text(placeholder) },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    IconButton(onClick = search::clear) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .focusRequester(focusRequester),
            )
        }
        content(Modifier.weight(1f).fillMaxWidth())
    }
}

@Composable
fun Btn(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = icon, contentDescription = label)
    }
}

@Composable
fun Line(text: String, style: TextStyle = LocalTextStyle.current) {
    Text(
        text = text,
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun SongRow(
    song: Song,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    val leading: @Composable () -> Unit = {
        Art(
            song = song,
            modifier = Modifier
                .size(48.dp)
                .clip(MaterialTheme.shapes.small),
        )
    }
    val supporting: @Composable () -> Unit = { Line(song.artist) }
    val content: @Composable () -> Unit = { Line(song.title) }

    if (onClick != null) {
        ListItem(
            onClick = onClick,
            modifier = modifier,
            leadingContent = leading,
            trailingContent = trailing,
            supportingContent = supporting,
            content = content,
        )
    } else {
        ListItem(
            modifier = modifier,
            leadingContent = leading,
            trailingContent = trailing,
            supportingContent = supporting,
            content = content,
        )
    }
}

private const val ART_SIZE_STEP_PX = 64
private const val ART_MAX_SIZE_PX = 2048

private fun bucketArtSize(pixels: Int): Int =
    (((pixels + ART_SIZE_STEP_PX - 1) / ART_SIZE_STEP_PX) * ART_SIZE_STEP_PX)
        .coerceIn(ART_SIZE_STEP_PX, ART_MAX_SIZE_PX)

@Composable
fun Art(song: Song, modifier: Modifier) {
    val context = LocalContext.current
    var targetSize by remember { mutableStateOf<IntSize?>(null) }
    var bitmap by remember(song.uri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(song.uri, targetSize) {
        val size = targetSize ?: return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.loadThumbnail(
                    song.uri,
                    Size(size.width, size.height),
                    null,
                )
            }.getOrNull()
        }
        // Keep the existing bitmap visible while upgrading resolution to avoid flashing.
        if (loaded != null || bitmap == null) {
            bitmap = loaded
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { measured ->
                if (measured.width <= 0 || measured.height <= 0) return@onSizeChanged
                val bucketed = IntSize(
                    width = bucketArtSize(measured.width),
                    height = bucketArtSize(measured.height),
                )
                val current = targetSize
                if (current == null || bucketed.width > current.width || bucketed.height > current.height) {
                    targetSize = bucketed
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
