package com.akumaki.strum.android.listentogether

import com.akumaki.strum.shared.listentogether.ListenTogetherTrackResolver
import com.akumaki.strum.shared.listentogether.toSongItem
import com.akumaki.strum.shared.model.SongItem

internal fun androidListenTogetherTrackResolver(
    metadata: suspend (String) -> SongItem?,
    fallbackArtist: suspend () -> String,
): ListenTogetherTrackResolver =
    ListenTogetherTrackResolver { track ->
        metadata(track.id) ?: track.toSongItem(
            fallbackArtist = fallbackArtist(),
            omitNonPositiveDuration = true,
        )
    }
