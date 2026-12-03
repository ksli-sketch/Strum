package com.akumaki.strum.android.di

import android.app.Application
import com.akumaki.strum.android.R
import com.akumaki.strum.android.data.PlayHistoryRepository
import com.akumaki.strum.android.playback.AndroidPlayerPlatformServices
import com.akumaki.strum.android.playback.PlayerConnection
import com.akumaki.strum.android.viewmodels.AboutArtistViewModel
import com.akumaki.strum.android.viewmodels.AlbumViewModel
import com.akumaki.strum.android.viewmodels.ArtistViewModel
import com.akumaki.strum.android.viewmodels.BrowseViewModel
import com.akumaki.strum.android.viewmodels.HistoryViewModel
import com.akumaki.strum.android.viewmodels.HomeViewModel
import com.akumaki.strum.android.viewmodels.LibraryViewModel
import com.akumaki.strum.android.viewmodels.PlaybackViewModel
import com.akumaki.strum.android.viewmodels.PlaylistViewModel
import com.akumaki.strum.android.viewmodels.SearchViewModel
import com.akumaki.strum.android.viewmodels.StatsViewModel
import com.akumaki.strum.shared.api.artwork.AnimatedArtworkService
import com.akumaki.strum.shared.api.artwork.DirectCanvasProvider
import com.akumaki.strum.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelsModule =
    module {
        singleOf(::PlayHistoryRepository)

        viewModel { StatsViewModel(get<PlayHistoryRepository>()) }

        viewModel { params ->
            AlbumViewModel(
                params.getOrNull(),
                get(),
                get(),
                get<CoroutineScope>(),
            )
        }

        singleOf(::AnimatedArtworkService)

        viewModel { params ->
            BrowseViewModel(params[0], params[1], params[2], params[3])
        }

        viewModel { params ->
            ArtistViewModel(params.getOrNull(), get(), get(), get<CoroutineScope>())
        }

        viewModel { (id: String, name: String) -> AboutArtistViewModel(id, name) }

        viewModel {
            PlaybackViewModel(
                androidContext().applicationContext as Application,
                get(),
                get(),
            )
        }

        viewModel { HistoryViewModel(get<PlayHistoryRepository>(), get<CoroutineScope>()) }
        viewModelOf(::LibraryViewModel)
        viewModel {
            HomeViewModel(
                database = get(),
                likedSongsName = androidContext().getString(R.string.liked_songs),
            )
        }
        viewModelOf(::SearchViewModel)
        single { DirectCanvasProvider(get()) }

        viewModel { params ->
            PlaylistViewModel(
                params.getOrNull(),
                get(),
                get<CoroutineScope>(),
                thumbnailHint = params[1],
            )
        }

        single {
            PlayerViewModel(
                playerConnection = get<PlayerConnection>(),
                imageLoader = get(),
                platformContext = androidContext().applicationContext,
                platform = AndroidPlayerPlatformServices(androidContext().applicationContext, get(), get()),
                lyricsRepository = get(),
                animatedArtworkService = get(),
                musicVideoResolver = get(),
                viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            )
        }
    }
