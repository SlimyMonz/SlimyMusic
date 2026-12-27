package com.monz.slimymusic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Stable
class NowPlayingController {
    var player by mutableStateOf<MediaController?>(null)
        internal set
    var expanded by mutableStateOf(false)
        private set

    // Incremented on Player.Listener events so Compose re-reads MediaController state.
    private var tick by mutableIntStateOf(0)

    val isPlaying: Boolean get() = tick.let { player?.isPlaying == true }
    val duration: Long get() = tick.let { player?.duration?.coerceAtLeast(1L) ?: 1L }
    val shuffleEnabled: Boolean get() = tick.let { player?.shuffleModeEnabled == true }
    val repeatMode: Int get() = tick.let { player?.repeatMode ?: Player.REPEAT_MODE_OFF }
    val currentPosition: Long get() = player?.currentPosition ?: 0L

    fun currentSong(songs: List<Song>): Song? =
        tick.let { songs.find { it.uri.toString() == player?.currentMediaItem?.mediaId } }

    fun play(list: List<Song>, index: Int) {
        player?.run {
            setMediaItems(list.map { it.toMediaItem() }, index, 0)
            prepare()
            play()
        }
    }

    fun togglePlayPause() {
        player?.let { if (it.isPlaying) it.pause() else it.play() }
    }

    fun skipPrevious() {
        player?.seekToPrevious()
    }

    fun skipNext() {
        player?.seekToNext()
    }

    fun seekTo(positionMs: Long) {
        player?.seekTo(positionMs)
    }

    fun setShuffle(enabled: Boolean) {
        player?.shuffleModeEnabled = enabled
    }

    fun cycleRepeat() {
        player?.let { controller ->
            controller.repeatMode = when (controller.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun open() {
        expanded = true
    }

    fun close() {
        expanded = false
    }

    internal fun onPlayerEvents() {
        tick++
    }
}

@Composable
fun rememberNowPlayingController(player: MediaController?): NowPlayingController {
    val controller = remember { NowPlayingController() }
    controller.player = player
    DisposableEffect(player, controller) {
        val listener = object : Player.Listener {
            override fun onEvents(p: Player, events: Player.Events) {
                controller.onPlayerEvents()
            }
        }
        player?.addListener(listener)
        onDispose { player?.removeListener(listener) }
    }
    return controller
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(controller: NowPlayingController, song: Song) {
    if (!controller.expanded) return

    ModalBottomSheet(
        onDismissRequest = controller::close,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        NowPlaying(controller = controller, song = song)
    }
}

@Composable
fun NowPlaying(controller: NowPlayingController, song: Song) {
    var position by remember { mutableLongStateOf(0L) }
    var dragFraction by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(song, controller.player) {
        while (true) {
            position = controller.currentPosition
            delay(500.milliseconds)
        }
    }

    val length = controller.duration
    val playing = controller.isPlaying
    val shuffle = controller.shuffleEnabled
    val repeat = controller.repeatMode
    val sliderState = rememberSliderState()
    LaunchedEffect(position, length, dragFraction) {
        if (dragFraction == null) {
            sliderState.value = (position.toFloat() / length).coerceIn(0f, 1f)
        }
    }

    val sliderColors = SliderDefaults.colors()
    val waveAmplitude = if (playing && dragFraction == null) 1f else 0f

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
            Art(
                song = song,
                modifier = Modifier
                    .size(maxArtSize)
                    .clip(MaterialTheme.shapes.extraLarge),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Line(song.title, MaterialTheme.typography.headlineSmallEmphasized)
                Line(song.artist)
                Spacer(Modifier.height(20.dp))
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
                            controller.seekTo(targetMs)
                        }
                        dragFraction = null
                    },
                    colors = sliderColors,
                    track = { state ->
                        LinearWavyProgressIndicator(
                            progress = { state.coercedValueAsFraction },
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconToggleButton(
                    checked = shuffle,
                    onCheckedChange = controller::setShuffle,
                ) {
                    Icon(imageVector = Icons.Rounded.Shuffle, contentDescription = "Shuffle")
                }
                Btn(Icons.Rounded.SkipPrevious, "Previous", controller::skipPrevious)
                FilledIconButton(
                    onClick = controller::togglePlayPause,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(80.dp),
                ) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play or pause",
                        modifier = Modifier.size(40.dp),
                    )
                }
                Btn(Icons.Rounded.SkipNext, "Next", controller::skipNext)
                IconToggleButton(
                    checked = repeat != Player.REPEAT_MODE_OFF,
                    onCheckedChange = { controller.cycleRepeat() },
                ) {
                    val repeatIcon = if (repeat == Player.REPEAT_MODE_ONE) {
                        Icons.Rounded.RepeatOne
                    } else {
                        Icons.Rounded.Repeat
                    }
                    Icon(imageVector = repeatIcon, contentDescription = "Repeat")
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
