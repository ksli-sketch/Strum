package com.akumaki.strum.shared.api

class PlaylistNotFoundException(
    val playlistId: String,
) : Exception()
