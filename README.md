# Downit

An Android front end for [yt-dlp](https://github.com/yt-dlp/yt-dlp), forked from
[Seal](https://github.com/JunkFood02/Seal) by JunkFood02 and its contributors,
and rebuilt with a new visual design.

Downit is a fork. The downloading work, the yt-dlp integration, the translations
and the architecture come from Seal under GPL-3.0. The upstream README is kept
unchanged as [README.upstream.md](README.upstream.md).

## What this fork changes

- A redesigned interface: matte-black dark theme, floating glass tab bar
  (Home / Downloads / Queue / Settings), iOS 7-style switches, a glass-knob
  slider, soft-glass capsules with moderate corners, and a custom line-icon
  set drawn on one grid.
- A home screen built around the link: paste, preview card, format/quality
  chips (1080p / 720p / 480p / MP3 audio / subtitles), a gradient download
  button and a progress card.
- YouTube cookies import (`cookies.txt`) and PO Token support in Settings.
- An in-app updater that checks this repository's GitHub Releases.
- Name and identity: the app is Downit, `applicationId` `com.mo3gza.downit`,
  so it installs next to upstream Seal instead of replacing it.
- Arabic (RTL) and English, following the system language and theme, on the
  system font.

## Build

You need JDK 17+ and the Android SDK (compileSdk 35).

```bash
git clone https://github.com/saeedoo09/downit.git
cd downit
./gradlew :app:assembleRelease
```

A release build is signed only when a `keystore.properties` file exists in the
repository root (it is git-ignored, and so are `*.jks` and `*.keystore`):

```properties
storeFile=/absolute/path/to/your.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Never commit a keystore or a password. This repository contains none.
Official signed releases are published by the project owner from this
repository's Releases page; builds signed with any other key are not official
and will not install over an official build.

## License

GPL-3.0, same as upstream Seal. See [LICENSE](LICENSE).
