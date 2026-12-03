package com.akumaki.strum.shared.utils

import kotlin.time.Clock

object StrumClock {
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()
}
