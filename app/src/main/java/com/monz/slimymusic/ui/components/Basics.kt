package com.monz.slimymusic.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow

/** An icon-only button. [label] is read aloud by screen readers. */
@Composable
fun IconActionButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = icon, contentDescription = label)
    }
}

/** Text cut off with "…" when it doesn't fit on one line. */
@Composable
fun SingleLineText(text: String, style: TextStyle = LocalTextStyle.current) {
    Text(
        text = text,
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun CenteredMessage(message: String, modifier: Modifier = Modifier) {
    Box(modifier, Alignment.Center) {
        Text(message)
    }
}
