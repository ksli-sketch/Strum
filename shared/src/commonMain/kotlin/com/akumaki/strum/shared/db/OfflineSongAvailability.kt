package com.akumaki.strum.shared.db

fun interface OfflineSongAvailability {
    suspend fun songIds(): Set<String>
}
