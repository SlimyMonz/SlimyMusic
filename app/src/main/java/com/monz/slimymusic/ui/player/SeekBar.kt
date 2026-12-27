package com.monz.slimymusic.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.monz.slimymusic.data.Song
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** Draggable progress through the current song, with elapsed and total time underneath. */
@Composable
fun SeekBar(state: PlayerUiState, controls: PlayerControls, song: Song) {
    var position by remember { mutableLongStateOf(0L) }
    // Non-null while the user is dragging, so playback progress doesn't move the thumb.
    var dragFraction by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(song) {
        while (true) {
            position = controls.currentPosition()
            delay(500.milliseconds)
        }
    }

    val length = state.duration
    val sliderState = rememberSliderState()
    LaunchedEffect(position, length, dragFraction) {
        if (dragFraction == null) {
            sliderState.value = (position.toFloat() / length).coerceIn(0f, 1f)
        }
    }

    val sliderColors = SliderDefaults.colors()
    val waveAmplitude = if (state.isPlaying && dragFraction == null) 1f else 0f

    Column(Modifier.fillMaxWidth()) {
        Slider(
            state = sliderState,
            onValueChange = { fraction ->
                dragFraction = fraction
                sliderState.value = fraction
            },
            onValueChangeFinished = {
                dragFraction?.let { fraction ->
                    val targetMs = (fraction * length).toLong()
                    position = targetMs
                    controls.seekTo(targetMs)
                }
                dragFraction = null
            },
            colors = sliderColors,
            track = { trackState ->
                LinearWavyProgressIndicator(
                    progress = { trackState.coercedValueAsFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics {},
                    color = sliderColors.activeTrackColor,
                    trackColor = sliderColors.inactiveTrackColor,
                    gapSize = 6.dp,
                    stopSize = 0.dp,
                    amplitude = { waveAmplitude },
                )
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(formatTime(position))
            Text(formatTime(length))
        }
    }
}

/** Formats milliseconds as minutes:seconds, for example 3:07. */
private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
