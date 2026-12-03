package com.akumaki.strum.shared.utils

import java.awt.Desktop
import java.awt.GraphicsEnvironment
import java.net.URI
import java.util.Locale
import kotlin.system.exitProcess

actual fun restartApp() {
    exitProcess(0)
}

actual fun getUrlHost(url: String): String? = runCatching { URI(url).host }.getOrNull()

private val ALLOWED_URL_SCHEMES = setOf("http", "https", "mailto")

private fun parseAllowedExternalUri(url: String): URI? {
    val trimmed = url.trim()
    val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
    return uri.takeIf { scheme in ALLOWED_URL_SCHEMES }
}

actual fun openUrl(url: String) {
    val uri = parseAllowedExternalUri(url) ?: return
    val normalizedUrl = uri.toASCIIString()
    if (OsUtil.isWindows) {
        runCatching {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri)
            }
        }
        return
    }
    val command =
        when {
            OsUtil.isLinux -> arrayOf("xdg-open", normalizedUrl)
            OsUtil.isMac -> arrayOf("open", normalizedUrl)
            else -> return
        }
    runCatching { ProcessBuilder(*command).start() }
}

actual fun tryOpenUrl(
    url: String,
    onResult: (Boolean) -> Unit,
) {
    val uri = parseAllowedExternalUri(url)
    if (uri == null) {
        onResult(false)
        return
    }
    if (runCatching {
            check(Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE))
            Desktop.getDesktop().browse(uri)
        }.isSuccess
    ) {
        onResult(true)
        return
    }
    val normalizedUrl = uri.toASCIIString()
    val fallbackOpened =
        when {
            OsUtil.isLinux -> runCatching { ProcessBuilder("xdg-open", normalizedUrl).start() }.isSuccess
            OsUtil.isMac -> runCatching { ProcessBuilder("open", normalizedUrl).start() }.isSuccess
            else -> false
        }
    onResult(fallbackOpened)
}

/** Physical monitor sizes for windows that AWT cannot see, such as native Wayland. Empty when unknown. */
@Volatile
var headlessDisplaySizes: () -> List<Pair<Int, Int>> = { emptyList() }

actual fun getDeviceDisplayMaxVideoHeight(): Int =
    runCatching {
        if (GraphicsEnvironment.isHeadless()) {
            val largest = headlessDisplaySizes().maxByOrNull { (width, height) -> width.toLong() * height }
            return largest?.let { (width, height) -> videoHeightFor(width, height) } ?: DEFAULT_DESKTOP_MAX_VIDEO_HEIGHT
        }
        val ge = GraphicsEnvironment.getLocalGraphicsEnvironment()
        val defaultDevice = ge.defaultScreenDevice
        val mode = defaultDevice.displayMode
        val transform = defaultDevice.defaultConfiguration.defaultTransform
        val scale = maxOf(transform.scaleX, transform.scaleY, 1.0)
        videoHeightFor((mode.width * scale).toInt(), (mode.height * scale).toInt())
    }.getOrDefault(DEFAULT_DESKTOP_MAX_VIDEO_HEIGHT)

private fun videoHeightFor(
    physicalWidth: Int,
    physicalHeight: Int,
): Int {
    val maxDim = maxOf(physicalWidth, physicalHeight)
    val minDim = minOf(physicalWidth, physicalHeight)
    return when {
        maxDim >= 3840 || minDim >= 2160 -> 2160
        maxDim >= 2560 || minDim >= 1440 -> 1440
        maxDim >= 1920 || minDim >= 1080 -> 1080
        maxDim >= 1280 || minDim >= 720 -> 720
        else -> 480
    }
}

private const val DEFAULT_DESKTOP_MAX_VIDEO_HEIGHT = 2160

actual fun getAppArchitecture(): String = checkNotNull(System.getProperty("os.arch"))

actual val isPullToRefreshSupported: Boolean = false

actual val isDesktop: Boolean = true

val desktopSystemLocale: Locale = Locale.getDefault()

actual fun getSystemLanguage(): String = desktopSystemLocale.language
