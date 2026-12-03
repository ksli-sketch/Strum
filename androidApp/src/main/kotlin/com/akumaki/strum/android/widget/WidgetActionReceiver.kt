package com.akumaki.strum.android.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.akumaki.strum.android.App
import com.akumaki.strum.android.playback.MusicService
import com.akumaki.strum.android.playback.PlayerConnection
import com.akumaki.strum.android.utils.launchAsync
import com.akumaki.strum.shared.db.MusicDatabase
import com.akumaki.strum.shared.db.entities.toSongItem
import com.akumaki.strum.shared.db.refreshHistoryPlaylist
import com.akumaki.strum.shared.model.BuiltinPlaylist
import com.akumaki.strum.shared.state.SongLikeState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext
import timber.log.Timber
import java.util.UUID

internal const val EXTRA_WIDGET_COMMAND_TOKEN = "com.akumaki.strum.android.widget.COMMAND_TOKEN"
internal val WIDGET_COMMAND_TOKEN: String = UUID.randomUUID().toString()

class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val serviceAction =
            when (intent.action) {
                MusicWidgetReceiver.ACTION_PLAY_PAUSE,
                MusicWidgetReceiver.ACTION_LIKE,
                MusicWidgetReceiver.ACTION_NEXT,
                MusicWidgetReceiver.ACTION_PREVIOUS,
                MusicWidgetReceiver.ACTION_UPDATE_WIDGET,
                PlaylistWidgetReceiver.ACTION_PLAY_TARGET,
                -> intent.action

                TurntableWidgetReceiver.ACTION_TURNTABLE_PLAY_PAUSE -> MusicWidgetReceiver.ACTION_PLAY_PAUSE

                TurntableWidgetReceiver.ACTION_TURNTABLE_NEXT -> MusicWidgetReceiver.ACTION_NEXT

                TurntableWidgetReceiver.ACTION_TURNTABLE_PREVIOUS -> MusicWidgetReceiver.ACTION_PREVIOUS

                TurntableWidgetReceiver.ACTION_UPDATE_TURNTABLE_WIDGET -> MusicWidgetReceiver.ACTION_UPDATE_WIDGET

                else -> null
            } ?: return

        launchAsync {
            try {
                val app = context.applicationContext as App
                app.startup.await()
                if (!app.onboardingManager.isComplete) return@launchAsync
                if (serviceAction == MusicWidgetReceiver.ACTION_UPDATE_WIDGET) {
                    if (MusicService.isRunning) {
                        context.startService(Intent(context, MusicService::class.java).setAction(serviceAction))
                    } else {
                        val widgets = AppWidgetManager.getInstance(context)
                        if (widgets == null) {
                            GlobalContext.get().get<StrumWidgetManager>().refreshProgressDemand()
                            GlobalContext.get().get<PlaylistWidgetManager>().stopObservation()
                            return@launchAsync
                        }
                        val manager = GlobalContext.get().get<StrumWidgetManager>()
                        manager.updateIdleMusicWidgets(widgets.getAppWidgetIds(ComponentName(context, MusicWidgetReceiver::class.java)))
                        manager.updateIdleExpressiveWidgets(
                            widgets.getAppWidgetIds(ComponentName(context, ExpressiveWidgetReceiver::class.java)),
                        )
                        manager.updateIdleTurntableWidgets(
                            widgets.getAppWidgetIds(ComponentName(context, TurntableWidgetReceiver::class.java)),
                        )
                        if (MusicService.isRunning) {
                            context.startService(Intent(context, MusicService::class.java).setAction(serviceAction))
                        }
                    }
                    return@launchAsync
                }
                val connection = GlobalContext.get().get<PlayerConnection>()
                when (serviceAction) {
                    MusicWidgetReceiver.ACTION_PLAY_PAUSE -> {
                        connection.togglePlayPauseFromWidget()
                    }

                    MusicWidgetReceiver.ACTION_NEXT -> {
                        connection.skipToNext()
                    }

                    MusicWidgetReceiver.ACTION_PREVIOUS -> {
                        connection.skipToPrevious()
                    }

                    MusicWidgetReceiver.ACTION_LIKE -> {
                        connection.awaitConnected()
                        connection.currentSong.value?.let(SongLikeState::toggleLike)
                    }

                    PlaylistWidgetReceiver.ACTION_PLAY_TARGET -> {
                        val id = intent.getStringExtra(PlaylistWidgetReceiver.EXTRA_TARGET_ID) ?: return@launchAsync
                        val title = intent.getStringExtra(PlaylistWidgetReceiver.EXTRA_TARGET_TITLE)
                        val type =
                            intent.getStringExtra(PlaylistWidgetReceiver.EXTRA_TARGET_TYPE)
                        if (type == PlaylistWidgetReceiver.TARGET_TYPE_ONLINE && BuiltinPlaylist.fromId(id) == null) {
                            connection.playPlaylist(id, title.orEmpty())
                        } else {
                            val songs =
                                withContext(Dispatchers.IO) {
                                    val database = GlobalContext.get().get<MusicDatabase>()
                                    val builtin = widgetBuiltinPlaylist(type, id)
                                    if (builtin != null) {
                                        database.widgetBuiltinSongs(builtin)
                                    } else if (type == PlaylistWidgetReceiver.TARGET_TYPE_LOCAL) {
                                        database.refreshHistoryPlaylist(id)
                                        database
                                            .dao()
                                            .playlistSongs(id)
                                            .first()
                                            .map { it.song.toSongItem() }
                                    } else {
                                        emptyList()
                                    }
                                }
                            if (songs.isNotEmpty()) connection.playQueue(songs, queueTitle = title, finite = true)
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Timber.w(error, "Widget action could not start playback")
            }
        }
    }
}
