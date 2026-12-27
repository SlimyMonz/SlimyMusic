package com.monz.slimymusic.playback

import android.content.ComponentName
import android.content.Context
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

/** Starts connecting to [PlaybackService]. The controller arrives later, through the future. */
fun connectToPlaybackService(context: Context): ListenableFuture<MediaController> {
    val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
    return MediaController.Builder(context, token).buildAsync()
}
