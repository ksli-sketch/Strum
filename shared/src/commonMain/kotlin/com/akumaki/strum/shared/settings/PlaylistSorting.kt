package com.akumaki.strum.shared.settings

import com.akumaki.strum.shared.model.CollectionSort
import com.akumaki.strum.shared.model.PlaylistSongSort
import com.akumaki.strum.shared.model.SortDirection
import kotlinx.serialization.Serializable

@Serializable
data class SavedPlaylistSongSorting(
    val sort: PlaylistSongSort,
    val direction: SortDirection,
)

@Serializable
data class SavedPlaylistCollectionSorting(
    val sort: CollectionSort,
    val direction: SortDirection,
)
