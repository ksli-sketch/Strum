/**
 * Akumaki (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.akumaki.strum.desktop.di

import com.akumaki.strum.desktop.state.playback.PlayerState
import com.akumaki.strum.desktop.storage.DownloadManager
import com.akumaki.strum.desktop.storage.SongCacheManager
import com.akumaki.strum.desktop.storage.desktopSongOfflineAvailability
import com.akumaki.strum.desktop.youtube.DesktopPageBoundTokenRuntime
import com.metrolist.innertubex.extraction.TokenProvider
import com.akumaki.strum.shared.db.MusicDatabase
import com.akumaki.strum.shared.db.OfflineSongAvailability
import com.akumaki.strum.shared.db.daos.DatabaseDao
import com.akumaki.strum.shared.db.getDatabaseBuilder
import com.akumaki.strum.shared.youtube.playback.DesktopTokenProvider
import com.akumaki.strum.shared.youtube.playback.LocalAudioSource
import org.koin.dsl.module

val composeStateModule =
    module {
        single<MusicDatabase> { getDatabaseBuilder().build() }
        single<LocalAudioSource> {
            LocalAudioSource { id, song ->
                DownloadManager.getLocalPlaybackResource(id, song) ?: SongCacheManager.getCachedPlaybackResource(id, song)
            }
        }
        single<DatabaseDao> { get<MusicDatabase>().dao() }
        single<OfflineSongAvailability> { desktopSongOfflineAvailability(get()) }
        single { DesktopPageBoundTokenRuntime() }
        single<TokenProvider> {
            DesktopTokenProvider(get<DesktopPageBoundTokenRuntime>()) {
                val queue = PlayerState.queue.snapshots.value
                queue.displayedItems
                    .asSequence()
                    .drop(queue.currentIndex + 1)
                    .take(2)
                    .map { it.id }
                    .toList()
            }
        }
    }
