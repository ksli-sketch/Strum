package com.akumaki.strum.shared.ui.utils

import com.akumaki.strum.shared.crash.FileCrashStore
import com.akumaki.strum.shared.utils.XdgUtils
import java.io.File

internal actual suspend fun diagnosticDeviceInfo(): DiagnosticDeviceInfo =
    DiagnosticDeviceInfo(
        platform = System.getProperty("os.name"),
        version = System.getProperty("os.version"),
        device = System.getProperty("os.arch"),
        crashes = runCatching { FileCrashStore(File(XdgUtils.getXdgDataHome(), "strum/crashes")).count() }.getOrNull(),
    )
