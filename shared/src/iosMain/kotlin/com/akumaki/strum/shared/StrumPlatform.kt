package com.akumaki.strum.shared

import com.akumaki.strum.shared.api.artwork.AnimatedArtworkService
import com.akumaki.strum.shared.api.lastfm.LastFM
import com.akumaki.strum.shared.auth.AuthManager
import com.akumaki.strum.shared.backup.IosBackupRestoreManager
import com.akumaki.strum.shared.db.MusicDatabase
import com.akumaki.strum.shared.db.daos.DatabaseDao
import com.akumaki.strum.shared.db.getDatabaseBuilder
import com.akumaki.strum.shared.discord.DiscordRpcManager
import com.akumaki.strum.shared.playback.MusicPlayer
import com.akumaki.strum.shared.repository.LyricsRepository
import com.akumaki.strum.shared.scrobble.ScrobbleSessions
import com.akumaki.strum.shared.settings.BlockedContent
import com.akumaki.strum.shared.settings.Settings
import com.akumaki.strum.shared.state.GlobalYouTube
import com.akumaki.strum.shared.state.SongLikeState
import com.akumaki.strum.shared.state.coreModule
import com.akumaki.strum.shared.youtube.di.sharedModule
import com.akumaki.strum.shared.youtube.playback.StreamResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

object StrumPlatform {
    private var isInitialized = false

    fun initialize() {
        if (isInitialized) return
        IosBackupRestoreManager().recoverInterruptedRestore()
        isInitialized = true
        startKoin {
            modules(
                coreModule,
                sharedModule,
                module {
                    single<MusicDatabase> { getDatabaseBuilder(null).build() }
                    single<DatabaseDao> { get<MusicDatabase>().dao() }
                    single { AnimatedArtworkService(GlobalYouTube.client) }
                    single { MusicPlayer(animatedArtworkService = get()) }
                },
            )
        }

        LastFM.initialize(
            apiKey = BuildConfig.LASTFM_API_KEY,
            secret = BuildConfig.LASTFM_SECRET,
        )
        LastFM.sessionKey = Settings.shared.lastFmSession.ifBlank { null }
        ScrobbleSessions.restorePersistedAccounts()

        AuthManager().restorePersistedSession()

        val startupScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
        startupScope.launch {
            BlockedContent.refreshAiSlopBlocklist()
        }
        startupScope.launch {
            runCatching {
                KoinPlatform.getKoin().get<StreamResolver>().prewarm()
            }
        }
    }

    suspend fun reopenDatabaseAfterRestore(): MusicDatabase {
        val koin = KoinPlatform.getKoin()
        val database = getDatabaseBuilder(null).build()
        koin.declare(database)
        koin.declare(database.dao())
        koin.declare(MusicPlayer(animatedArtworkService = koin.get()))
        koin.declare(
            LyricsRepository(
                lyricsClient = koin.get(),
                lyricsTranslationClient = koin.get(),
                databaseDao = database.dao(),
                youtubeLyricsApi = koin.get(),
                aiModelCatalog = koin.get(),
            ),
        )
        refreshRestoredSettings()
        return database
    }

    suspend fun refreshRestoredSettings() {
        DiscordRpcManager.reloadAfterRestore(GlobalYouTube.client)
        AuthManager().restorePersistedSession()
        ScrobbleSessions.restorePersistedAccounts()
        SongLikeState.refreshFromSettings()
    }
}
