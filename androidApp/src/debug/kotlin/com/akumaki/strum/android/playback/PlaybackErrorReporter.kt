package com.akumaki.strum.android.playback

import com.akumaki.strum.shared.model.SongItem
import com.akumaki.strum.shared.playback.PlaybackErrorContext
import com.akumaki.strum.shared.youtube.playback.PlaybackResource

internal object PlaybackErrorReporter {
    fun setActivePlayback(
        song: SongItem,
        resource: PlaybackResource?,
    ) = Unit

    fun clearActivePlayback() = Unit

    fun report(
        error: Throwable,
        context: PlaybackErrorContext,
    ) = Unit
}
