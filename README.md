# Strum

Strum is a cross-platform music streaming client created by **Akumaki**, supporting Android, Desktop (Linux, macOS, Windows), and iOS.

## Features

- Stream music and podcasts with synchronized lyrics and gapless playback
- Offline downloads and local audio caching
- Library management, playlists, listening history, and backup/restore
- Chromecast, DLNA, and local Device Connect support
- Listen Together rooms and audio effects

## Modules

- `shared` — Kotlin Multiplatform core logic, database, audio/video playback, and Compose Multiplatform UI
- `androidApp` — Android, Android Auto, and Android TV application
- `desktopApp` — JVM Desktop application (Linux, macOS, Windows)
- `iosApp` — iOS application wrapper
- `listenTogetherProto` — Protocol Buffers definitions for Listen Together
- `opusDecoder` — Native Opus audio decoder module
- `strum-wv2-helper` — Windows WebView2 authentication helper

## License

Strum is licensed under the GNU General Public License v3.0 (GPL-3.0). See `LICENSE` for details. Third-party dependency licenses remain intact in their respective directories.
