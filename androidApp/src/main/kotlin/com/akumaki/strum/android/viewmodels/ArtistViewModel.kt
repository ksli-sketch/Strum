package com.akumaki.strum.android.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akumaki.strum.shared.api.artwork.AnimatedArtworkService
import com.akumaki.strum.shared.db.MusicDatabase
import kotlinx.coroutines.CoroutineScope
import com.akumaki.strum.shared.viewmodels.ArtistViewModel as SharedArtistViewModel

class ArtistViewModel(
    artistId: String? = null,
    animatedArtworkService: AnimatedArtworkService,
    database: MusicDatabase,
    applicationScope: CoroutineScope,
) : ViewModel() {
    val shared = SharedArtistViewModel(artistId, viewModelScope, animatedArtworkService, database, applicationScope)
}
