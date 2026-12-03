package com.akumaki.strum.shared.utils

import com.akumaki.strum.shared.BuildConfig

fun isCrashReportingAvailable(appVersion: String = BuildConfig.APP_VERSION): Boolean = '+' !in appVersion
