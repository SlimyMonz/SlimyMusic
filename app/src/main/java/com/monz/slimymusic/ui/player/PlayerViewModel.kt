package com.monz.slimymusic.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.google.common.util.concurrent.ListenableFuture
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.playback.connectToPlaybackService
import com.monz.slimymusic.playback.toMediaItem
import java.util.concurrent.Executor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Holds the connection to the playback service and mirrors the player into [uiState]. */
class PlayerViewModel(
    private val connection: ListenableFuture<MediaController>,
    mainExecutor: Executor,
) : ViewModel(), PlayerControls {
    private val mutableUiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = mutableUiState.asStateFlow()

    /** Null until connected. Controls do nothing until then. */
    private var player: MediaController? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            updateFrom(player)
        }
    }

    init {
        connection.addListener(
            {
                if (!connection.isCancelled) {
                    val controller = connection.get()
                    player = controller
                    controller.addListener(listener)
                    updateFrom(controller)
                }
            },
            mainExecutor,
        )
    }

    override fun onCleared() {
        player?.removeListener(listener)
        player = null
        MediaController.releaseFuture(connection)
    }

    private fun updateFrom(player: Player) {
        mutableUiState.update {
            it.copy(
                currentMediaId = player.currentMediaItem?.mediaId,
                isPlaying = player.isPlaying,
                duration = player.duration.coerceAtLeast(1L),
                shuffleEnabled = player.shuffleModeEnabled,
                repeatMode = player.repeatMode,
            )
        }
    }

    /** Replaces the queue with [songs] and starts playing at [index]. */
    fun play(songs: List<Song>, index: Int) {
        player?.run {
            setMediaItems(songs.map { it.toMediaItem() }, index, 0)
            prepare()
            play()
        }
    }

    override fun currentPosition(): Long = player?.currentPosition ?: 0L

    override fun togglePlayPause() {
        player?.let { if (it.isPlaying) it.pause() else it.play() }
    }

    override fun skipPrevious() {
        player?.seekToPrevious()
    }

    override fun skipNext() {
        player?.seekToNext()
    }

    override fun seekTo(positionMs: Long) {
        player?.seekTo(positionMs)
    }

    override fun setShuffle(enabled: Boolean) {
        player?.shuffleModeEnabled = enabled
    }

    override fun cycleRepeat() {
        player?.let { controller ->
            controller.repeatMode = when (controller.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    override fun openSheet() {
        mutableUiState.update { it.copy(isSheetOpen = true) }
    }

    override fun closeSheet() {
        mutableUiState.update { it.copy(isSheetOpen = false) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                PlayerViewModel(connectToPlaybackService(app), app.mainExecutor)
            }
        }
    }
}
