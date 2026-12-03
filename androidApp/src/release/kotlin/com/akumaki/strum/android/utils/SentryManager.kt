/*
 * Akumaki (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.akumaki.strum.android.utils

import android.app.Application
import com.akumaki.strum.shared.BuildConfig
import com.akumaki.strum.shared.playback.PlaybackClientStats
import com.akumaki.strum.shared.settings.Settings
import com.akumaki.strum.shared.utils.PLAYBACK_CLIENT_STATS_MESSAGE
import com.akumaki.strum.shared.utils.PLAYBACK_FAILURE_LOG_PREFIX
import com.akumaki.strum.shared.utils.isCrashReportingAvailable
import com.akumaki.strum.shared.utils.sanitizeBreadcrumb
import com.akumaki.strum.shared.utils.sanitizeSentryEvent
import com.akumaki.strum.shared.utils.sendPlaybackClientStats
import io.sentry.Sentry
import io.sentry.SentryOptions
import io.sentry.android.core.SentryAndroid

internal fun androidSentryRelease(version: String): String = "com.akumaki.strum.music.kmp@$version"

object SentryManager {
    private lateinit var application: Application

    @Synchronized
    fun initialize(application: Application) {
        this.application = application
        applyEnabled(Settings.shared.sentryEnabled)
    }

    @Synchronized
    fun setEnabled(enabled: Boolean) {
        Settings.shared.sentryEnabled = enabled
        applyEnabled(enabled)
    }

    suspend fun reportPlaybackClientStats() {
        val report = PlaybackClientStats.takeReportOnLaunch() ?: return
        if (Sentry.isEnabled()) sendPlaybackClientStats(report)
    }

    private fun applyEnabled(enabled: Boolean) {
        val dsn = System.getenv("SENTRY_DSN")?.trim().orEmpty()
        if (!enabled || !isCrashReportingAvailable() || dsn.isEmpty() || !::application.isInitialized) {
            Sentry.close()
            return
        }
        if (Sentry.isEnabled()) return

        SentryAndroid.init(application) { options ->
            options.dsn = dsn
            options.release = androidSentryRelease(BuildConfig.APP_VERSION)
            BuildConfig.SOURCE_REVISION.takeIf(String::isNotBlank)?.let { options.setTag("source_revision", it) }
            options.sampleRate = 1.0
            options.tracesSampleRate = 0.0
            options.isDebug = false
            options.environment = "production"
            options.isAttachServerName = false
            options.isEnableUncaughtExceptionHandler = true
            options.isEnableAutoSessionTracking = true
            options.isAnrEnabled = true
            options.isAttachAnrThreadDump = false
            options.isTombstoneEnabled = true
            options.isAttachRawTombstone = true
            options.addInAppInclude("com.akumaki.strum")
            options.logs.isEnabled = true
            options.logs.beforeSend =
                SentryOptions.Logs.BeforeSendLogCallback { log ->
                    log.takeIf { it.body == PLAYBACK_CLIENT_STATS_MESSAGE || it.body.startsWith(PLAYBACK_FAILURE_LOG_PREFIX) }
                }
            options.beforeBreadcrumb =
                SentryOptions.BeforeBreadcrumbCallback { breadcrumb, _ ->
                    sanitizeBreadcrumb(breadcrumb)
                }
            options.beforeSend =
                SentryOptions.BeforeSendCallback { event, _ ->
                    event.takeUnless { it.getTag("playback.recovered") == "true" }?.let(::sanitizeSentryEvent)
                }
        }
    }
}
