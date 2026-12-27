package com.monz.slimymusic.ui.player

/** What the player UI can ask for. */
interface PlayerControls {
    /** Changes continuously, so it isn't part of [PlayerUiState] and the UI has to poll it. */
    fun currentPosition(): Long

    fun togglePlayPause()
    fun skipPrevious()
    fun skipNext()
    fun seekTo(positionMs: Long)
    fun setShuffle(enabled: Boolean)

    /** Off → repeat all → repeat one → off. */
    fun cycleRepeat()

    fun openSheet()
    fun closeSheet()
}
