<p align="center">
  <img src="docs/banner.png" alt="Downit — Any video, right on your phone." width="100%">
</p>

<p align="center">
  <a href="https://github.com/saeedoo09/downit/releases/latest"><img src="https://img.shields.io/github/v/release/saeedoo09/downit?color=00727F&amp;label=release" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/platform-Android%207%2B-3DDC84" alt="Platform: Android 7+">
  <img src="https://img.shields.io/badge/ABI-arm64--v8a-lightgrey" alt="ABI: arm64-v8a">
  <a href="https://github.com/saeedoo09/downit/actions/workflows/build.yml"><img src="https://img.shields.io/github/actions/workflow/status/saeedoo09/downit/build.yml/badge.svg" alt="Build APK"></a>
  <img src="https://img.shields.io/badge/license-GPL--3.0-2457D6" alt="License: GPL-3.0">
</p>

# Downit

**Downit downloads video and audio from the sites yt-dlp supports, and keeps them on your phone** — paste a link, pick a quality, done. No account, no ads, no tracking, in a calm matte-black interface that speaks Arabic and English.

## Features

- **Link-first Home** — paste a link, see a preview, pick 1080p / 720p / 480p, MP3 audio or subtitles, and download
- **Format & quality sheet** — every format and quality, with file sizes before you download
- **Download queue** — several downloads at once; pause, resume, retry failed ones; swipe to delete or pause
- **Downloads library** — filter by video or audio, with thumbnails, duration and size
- **Playlists** — pick the items you want from a playlist
- **Subtitles** — download them or embed them in the video
- **YouTube cookies & PO Token** — for videos that ask you to sign in
- **In-app updates** — for the app and for the yt-dlp engine
- **Arabic & English**, fully right-to-left, following your system language and theme

## Reach it from anywhere

| Access point | What it does |
|---|---|
| Share menu | "Download with Downit" from any app's share button |
| Paste button | Takes the link from your clipboard in one tap |
| Notification | Live progress for every download, with pause and cancel |
| Quick download | Share a link and the download starts in a small sheet, without opening the full app |

## Privacy first

- **No account, no ads, no tracking**
- The app goes online only to fetch the media you ask for and to check this repository's releases for updates
- Failure reports are off by default. If you turn them on in Settings > About, the app sends only the site name, the failure type and the app version. It never sends links, titles or file names.
- Cookies and your PO Token stay on your device
- Files are saved to the folder you choose, nowhere else

## Download

Get the APK from the **[latest release](https://github.com/saeedoo09/downit/releases/latest)** and install it on your device (you may need to allow installs from your browser or files app).

| | |
|---|---|
| Version | 1.7.1 |
| Package | `com.mo3gza.downit` |
| ABI | arm64-v8a |
| Android | 7.0 or newer |
| Size | about 40 MB |
| SHA-256 | listed in the build summary of each release run |

Official builds are signed with one key. A build signed with any other key is not official and will not install over an official one.

## Design

Downit's look is **matte black with glass** — a floating glass tab bar and sheets over a plain black background, with colour only where it means something: a teal-to-blue accent on switches, selections and progress. A near-white light theme follows your system. iOS-style switches, a glass-lens slider, custom line icons, and light haptic ticks you can turn off.

## Tech

Kotlin · Jetpack Compose · Room · yt-dlp · FFmpeg · youtubedl-android · OkHttp · Coil · MMKV

## Roadmap

- **Phase 1** — new design and identity, queue, library, format sheet, cookies & PO Token, in-app updates
- **Phase 2** — swipe actions in the queue, site icons on cards, gradient progress in notifications, one-tap download in your last chosen quality

## Permissions

Internet (downloads, update checks) · Notifications (progress) · Storage (saving files) · Foreground service (keeps downloads running) · Battery optimisation, optional (downloads in the background) · Install packages (in-app updates) · Microphone (nothing today; reserved)

## Build

You need JDK 21+ and the Android SDK (compileSdk 35, minSdk 24).

```bash
git clone https://github.com/saeedoo09/downit.git
cd downit
./gradlew :app:assembleRelease
```

A release build is signed only when a `keystore.properties` file exists in the repository root. It is git-ignored, and so are `*.jks`, `*.keystore` and `*.p12`. Never commit a keystore or a password; this repository contains none.

## CI

Every push runs the **Build APK** workflow: it builds the release APK, checks the archive, records its size and SHA-256 in the run summary, and attaches the APK to the run.

## Credits

Downit is a modified version of **[Seal](https://github.com/JunkFood02/Seal)** by JunkFood02 and its contributors, under GPL-3.0. The design and identity are new; the download engine, formats and playlists come from Seal.

Built on [yt-dlp](https://github.com/yt-dlp/yt-dlp) (Unlicense), [youtubedl-android](https://github.com/yausername/youtubedl-android) (GPL-3.0) and [FFmpeg](https://ffmpeg.org) (GPL-2.0).

## License

GPL-3.0. See [LICENSE](LICENSE).
