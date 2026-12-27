package com.monz.slimymusic.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.monz.slimymusic.data.Song

/** Artwork, title and artist. The row is only clickable when [onClick] is given. */
@Composable
fun SongRow(
    song: Song,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    val leading: @Composable () -> Unit = {
        AlbumArt(
            song = song,
            modifier = Modifier
                .size(48.dp)
                .clip(MaterialTheme.shapes.small),
        )
    }
    val supporting: @Composable () -> Unit = { SingleLineText(song.artist) }
    val content: @Composable () -> Unit = { SingleLineText(song.title) }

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
