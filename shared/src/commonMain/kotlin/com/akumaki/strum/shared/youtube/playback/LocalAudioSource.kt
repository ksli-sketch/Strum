package com.akumaki.strum.shared.youtube.playback

import com.akumaki.strum.shared.model.SongItem

fun interface LocalAudioSource {
    suspend fun resolve(
        videoId: String,
        song: SongItem?,
    ): PlaybackResource?
}
