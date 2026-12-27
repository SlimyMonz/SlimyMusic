package com.monz.slimymusic.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.ui.components.AlbumArt
import com.monz.slimymusic.ui.components.SingleLineText

/** The full-screen player. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(state: PlayerUiState, controls: PlayerControls, song: Song) {
    ModalBottomSheet(
        onDismissRequest = controls::closeSheet,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        NowPlayingContent(state = state, controls = controls, song = song)
    }
}

/** Artwork, then title and seek bar, then playback buttons. */
@Composable
private fun NowPlayingContent(state: PlayerUiState, controls: PlayerControls, song: Song) {
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.92f),
    ) {
        val maxArtSize = minOf(maxWidth - 48.dp, maxHeight * 0.48f, 420.dp).coerceAtLeast(160.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            AlbumArt(
                song = song,
                modifier = Modifier
                    .size(maxArtSize)
                    .clip(MaterialTheme.shapes.extraLarge),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SingleLineText(song.title, MaterialTheme.typography.headlineSmallEmphasized)
                SingleLineText(song.artist)
                Spacer(Modifier.height(20.dp))
                SeekBar(state = state, controls = controls, song = song)
            }
            PlaybackControls(state = state, controls = controls)
        }
    }
}
