<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="120" height="120" alt="Downit icon">

# Downit

**A redesigned Android front end for [yt-dlp](https://github.com/yt-dlp/yt-dlp) — download video and audio from the sites yt-dlp supports, in a calm matte-black interface.**

واجهة أندرويد جديدة لـ yt-dlp لتنزيل الفيديو والصوت، بتصميم هادي ودعم كامل للعربية.

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-7.0%2B-green.svg)](#build)
[![Fork of Seal](https://img.shields.io/badge/fork%20of-Seal-lightgrey.svg)](https://github.com/JunkFood02/Seal)

</div>

## Screenshots

| Home (Arabic, dark) | Downloads (English, dark) | Settings (Arabic, light) |
| :---: | :---: | :---: |
| <img src="app/src/test/snapshots/images/com.junkfood.seal_DownitScreenshotTest_homeArDark_home-ar-dark.png" width="240" alt="Home, Arabic, dark"> | <img src="app/src/test/snapshots/images/com.junkfood.seal_DownitScreenshotTest_downloadsEnDark_downloads-en-dark.png" width="240" alt="Downloads, English, dark"> | <img src="app/src/test/snapshots/images/com.junkfood.seal_DownitScreenshotTest_settingsArLight_settings-ar-light.png" width="240" alt="Settings, Arabic, light"> |

## Features

- **Link-first home screen** — paste a link, see a preview card, pick a
  format/quality chip (1080p / 720p / 480p / MP3 audio / subtitles), and
  download with a progress card in place.
- **Floating glass tab bar** — Home, Downloads, Queue and Settings, with a
  sliding active highlight; downloads in progress live in the Queue tab.
- **Matte-black dark theme** and a near-white light theme, following the
  system setting, with a blue-to-violet accent gradient.
- **Custom line-icon set** drawn on one grid, iOS 7-style switches, a
  glass-knob slider, and soft-glass capsules with moderate corners.
- **Arabic (RTL) and English**, fully mirrored, on the system font — no
  bundled fonts.
- **YouTube cookies and PO Token** — import a Netscape `cookies.txt` file or
  generate cookies in the built-in WebView, and set a PO Token, from
  Settings → Network → Cookies. Useful when YouTube asks for sign-in.
- **In-app updates** — the app checks this repository's GitHub Releases and
  can download and install a newer official build.
- **Installs next to Seal** — `applicationId` is `com.mo3gza.downit`, so
  Downit and upstream Seal can coexist on the same phone.

Everything else — the yt-dlp integration, format selection, playlists,
subtitles, custom commands, translations and the underlying architecture —
comes from Seal.

## Download

Official signed builds are published on this repository's
[Releases page](https://github.com/saeedoo09/downit/releases). Builds signed
with any other key are not official and will not install over an official
build.

## Updates

Downit checks this repository's GitHub Releases for new versions
(Settings → About → Check for updates, or automatically if enabled) and
installs the APK matching your device's ABI. The bundled yt-dlp engine can
also be updated from inside the app.

## Build

You need JDK 17+ and the Android SDK (compileSdk 35, minSdk 24).

```bash
git clone https://github.com/saeedoo09/downit.git
cd downit
./gradlew :app:assembleRelease
```

A release build is signed only when a `keystore.properties` file exists in
the repository root (it is git-ignored, and so are `*.jks`, `*.keystore`
and `*.p12`):

```properties
storeFile=/absolute/path/to/your.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Never commit a keystore or a password. This repository contains none.

## About this fork

Downit is a fork of [Seal](https://github.com/JunkFood02/Seal) by JunkFood02
and its contributors. The downloading work, the yt-dlp integration, the
translations and the architecture are theirs, under GPL-3.0; this fork
rebuilds the interface and adds the features listed above. The upstream
README is kept unchanged as [README.upstream.md](README.upstream.md).

## License

GPL-3.0, same as upstream Seal. See [LICENSE](LICENSE).
