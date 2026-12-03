package com.akumaki.strum.desktop.state.content

import com.akumaki.strum.shared.db.entities.PlaylistEntity
import com.akumaki.strum.shared.db.hasCompleteStoredSongs
import com.akumaki.strum.shared.model.SongItem
import kotlinx.coroutines.Job

internal fun hasCompleteStoredPlaylist(
    playlist: PlaylistEntity,
    songs: List<SongItem>,
): Boolean = playlist.hasCompleteStoredSongs(songs)

internal suspend fun awaitCompletePlaylist(
    loadJob: Job?,
    hasMore: () -> Boolean,
): Boolean {
    if (hasMore()) loadJob?.join()
    return !hasMore()
}
