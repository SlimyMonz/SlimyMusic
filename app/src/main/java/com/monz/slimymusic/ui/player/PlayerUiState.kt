package com.monz.slimymusic.ui.player

import androidx.media3.common.Player

/** What the mini player and full-screen player show. */
data class PlayerUiState(
    val currentMediaId: String? = null,
    val isPlaying: Boolean = false,
    val duration: Long = 1L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val isSheetOpen: Boolean = false,
)
