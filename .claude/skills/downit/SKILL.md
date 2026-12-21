---
name: downit
description: Full working guide for the Downit Android app (this repo). Load it at the start of any task in this repo, before reading code, building, taking screenshots, committing or reporting to the user.
---

# Downit: working guide

## 1. The user and how to talk to them
- The user writes in **Egyptian Arabic**. Answer in Egyptian Arabic, short and direct, with no filler.
- They notice missed details and get annoyed by them. Before saying something is done, re-check every point they asked for, one by one.
- When they say «جاوب بس متبنيش», answer only: no builds and no edits.
- When they say «وقف», stop and start nothing new.
- **Honesty:**
  - Nothing has ever been tested on a real phone. Say so every time you report.
  - Screenshots come from Robolectric tests. Say that too.
  - Never call a plan or spec item "done" if it isn't in the real app code. The user once found fixes that existed only in the spec and not in the release.
- **Artifacts:** say "updated/created", never "published", and never mention "emulator".
- **Security:**
  - Signing uses 4 GitHub Secrets: `KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`. Their values are not in the repo.
  - The old key and password were pasted in an earlier chat. Remind the user to rotate them (new keystore + update the 4 Secrets) before distributing.
  - The user keeps the signing key («مفتاح التوقيع معايا»).

## 2. Repo, branch, CI
- Repo `saeedoo09/downit`.
- Work and push **only** on the branch the session names (last one: `claude/festive-meitner-de1q1y`).
- No PRs unless asked.
- `.github/workflows/build.yml` builds a signed `assembleGenericRelease` on every push:
  - **Branches:** a pre-release `test-<branch>` with asset `Downit-arm64.apk`.
  - **main:** the official release `v<version>`.
- Check CI after a push:
  ```
  gh api "repos/saeedoo09/downit/actions/runs?branch=<branch>&per_page=1" \
    --jq '.workflow_runs[0] | "\(.head_sha[0:7]) \(.status) \(.conclusion)"'
  ```
  Poll every ~15s until `completed`. A run takes about 5 minutes.

## 3. The app
- Downit is a fork of Seal (yt-dlp downloader).
- Stack: Kotlin, Jetpack Compose, Material3, Koin, Room, MMKV, Haze.
- `applicationId com.mo3gza.downit`, minSdk 24, targetSdk 35, flavor `generic`.
- Code lives in `app/src/main/java/com/mo3gza/downit/`.

**Download engine:**
- `download/QueueRules.kt`: the pure rules of the queue: `next()`, `waitingOrder()` and `move()`. A moved task keeps its place in `Task.Meta.position`, which is saved with the task.
- `download/DownloaderV2.kt`: the queue, with priority, moving (`move`, `moveFirst`, `moveLast`), max concurrent, real pause/resume, retries with backoff, and auto-resume when the network comes back.
- `download/Task.kt`, `TaskFactory.kt`.
- Direct-file engine: `DirectProbe.kt` follows redirects and reads name/size/ranges; `DirectDownloader.kt` downloads in up to 4 parts with Range and resumes from saved offsets, and throws `LinkExpiredException` on 403/404/410. `DirectFiles.kt` is part of it.
- `download/ScheduledDownloads.kt`: scheduling, plus the BOOT_COMPLETED / MY_PACKAGE_REPLACED receiver that resumes downloads.

**Reading links (more sites):**
- `util/LinkCleaner.kt` finds and cleans links in shared text (redirect wrappers, mirrors, links without a scheme).
- `util/LinkSource.kt` is *how* a link was read (referer, user agent, skipped extractor, legacy TLS). `DownloadUtil.fetchWithFallbacks` tries the next source after a failure, and the download reuses the one that worked.
- `util/VideoInfoJson.kt` reads both a single video and a page that holds several (`playlistCount`, `pageItem`).
- `util/MediaSniffer.kt` + `ui/page/sites/BrowserPage.kt`: a small WebView browser that catches the video of a page yt-dlp can't read. The pick goes Home as a `BrowserPick`.
- `util/Sites.kt` + `ui/page/sites/SitesPage.kt`: the known sites by group, then all of them from `res/raw/sites.txt`. Rebuild that file with `python3 scripts/update_sites.py` (needs `pip install yt-dlp`).

**Utilities (`util/`):**
- Download processing: `ProgressParser`, `FileKind` (type → icon and per-type folder), `FileNameTemplate`, `FileHash`.
- Data and settings: `FullBackup` (JSON backup), `PreferenceUtil` (MMKV keys), `DatabaseUtil`.
- Output: `NotificationUtil` (per-task Pause/Resume/Cancel, queue summary), `FailureKind` / `FailureReporter`.

**Screens:**
- Home: `DownitHome.kt` (`DownitHomeContent`, `LinkBox`, `RunningCard`, `CompactShareContent`), `HomeViewModel.kt`, `HomeDownload.kt` (duplicate and free-space checks), `DownloadPageV2.kt` (wiring), `SupportedSites.kt` (the sites fan + `DataSwitchPill`), `FileDownloadCard.kt`.
- Downloads/history: `ui/page/videolist/VideoListPage.kt` and `QueuePage.kt` (the `NowSection` with its Downloading/Queued split and multi-select). Shared pieces live in `DownloadsHero.kt`: `DownloadsBackdrop`, `DownloadsHeader`, `DownloadsHero` (the speed counter), `DownloadsMoreMenu`.
- Sheets and the ⋮ menu: `PropertiesSheet.kt` (IDM-style properties, refresh link), `DropMenu.kt` (the ⋮ "water-drop" menu).
- Idle decoration: `IdleDecor.kt` (grid, sparks, battery rest). Spec in `docs/IDLE-SCREENS.md`.
- Share window: `QuickDownloadActivity.kt`. It is the only share target: a small card over the source app. Order: video → file name → quality → «خيارات متقدمة». The rest stays hidden until tapped.
- Queue order: `ui/component/ReorderColumn.kt` (drag handle, plus TalkBack move up/down). The waiting list shows the real start order.
- Settings: `ui/page/settings/SettingsPage.kt`. Order: permissions (at the top only while one is missing, otherwise near the bottom), Downloads, Sites and accounts, Look and touch, Privacy and backup, About. Sub-pages: `download/DownloadBehaviourPage` (queue and retries), `directory/` (folders, `NamingSection`), `backup/BackupPage`, `network/` (sign-ins).
- About is `about/AboutPage.kt`, with `AboutContent` taking all state as params. Section order: header card, Updates, latest release, Download engine, Privacy, GitHub card, Project.

**Design:**
- The design language is **Kept 0.7.9**. All values are in `docs/KEPT-DESIGN.md`.
- Primitives: `ui/component/DownitPrimitives.kt` and `KeptComponents.kt`. Theme: `ui/theme/DownitDesign.kt` (`DownitColors`, `DownitShapes`, `isDownitDark`).
- Always reuse these components (dialogs are `KeptDialog`, menus `DropMenu`, choices `KeptSegmented` or `KeptChip`, history headers `TaperedSeparator`). Don't add raw Material components or new colors.
- Fonts: system font by default, with IBM Plex Sans Arabic as an option.
- Strings always go in both `res/values/strings.xml` and `res/values-ar/strings.xml`. The Arabic text is colloquial Egyptian or plain Arabic, matching the existing strings.
- Numbers are always Western digits: format with `Locale.US`, and pass numbers to string resources as text (`%1$s`), because `%1$d` prints Arabic digits on some phones.
- The version is set only in `buildSrc/src/main/kotlin/Version.kt` (`NAME` and `CODE`; raise both). Update the version row in `README.md` and the three `whats_new_*` strings with it.

## 4. Idle screens (grid + sparks)
Full spec and code are in `docs/IDLE-SCREENS.md`. Keep it in sync with `IdleDecor.kt` whenever you change either.

**Grid (`Modifier.idleGrid`):**
- 48dp squares with 1dp lines: white 3.5% in dark, black 5% in light. One vertical line sits on the screen centre.
- A primary-coloured radial glow (10% dark / 6% light), radius 65% of the width. Its `glowY` is 0.62 on idle Home and 0.4 after a link is pasted.
- The bottom 120dp fades into the background.

**Sparks (`GridSparks`):**
- **Content:** 22 sparks.
  - Home (`Mixed`): numbers, plus "Download", "Upload", ↓ and ↑.
  - Downloads (`Numbers`): speed numbers only.
- **Look:** each spark sits in one grid square. Random scale 0.7–1.6 (words up to 1.25), strength from {10,16,24,34,48,65}%, and 55% chance of blue.
- **Cycle:** 5.5–10.5 s.
  - 0–12%: rise 8dp while fading in.
  - 12–55%: hold.
  - 55–68%: fade out while rising 4dp.
  - Then hidden, and it jumps to a different free square.
- **Free square rules:**
  - not the same square as last time, and not one taken by another spark;
  - a word also reserves its side squares and keeps 70dp from the edges;
  - stays 8dp clear, measured from the edges of the text and not its centre, of `sparkObstacle` rects (title, ⋮, switch, sites, search, link box); a spark that something moves under leaves at once;
  - never under the status bar, never in the faded bottom;
  - if no square is free, wait 1.5 s and try again.
- **RTL:** laid out LTR on purpose with `align(AbsoluteAlignment.TopLeft).absoluteOffset(...)`, under `LocalLayoutDirection provides Ltr`. The text box uses `requiredWidth(140.dp)`, centred, `letterSpacing 0`. In screenshots some fading sparks look cut in half: that is only how tests draw faded layers, not the app. These fixed real clipping and mirroring bugs, so don't undo them.
- **When they show:**
  - Downloads: hidden while anything is downloading (the hero shows the real speed). They come back 5 s after the downloads stop (`rememberSparksOn`).
  - Home: hidden in the Ready state.
- **Battery:**
  - `rememberIdleRest()` + `Modifier.wakeOnTouch(rest)`: after 30 s without touch (`LocalIdleRestAfter`), every spark freezes. The first touch wakes them, and each finishes the round it froze in.
  - If the system animator scale is 0, sparks are off entirely.

## 5. Build and test in a fresh container
- **Compile:**
  ```
  ./gradlew --no-daemon --no-configuration-cache --max-workers=2 :app:compileGenericDebugKotlin
  ```
  Retry if Maven downloads fail with 429 or "Could not resolve".
- **Unit and screenshot tests** run on Robolectric 4.15.1, offline. Set the env vars in §6 first, then run:
  ```
  ./gradlew --no-daemon --no-configuration-cache --max-workers=2 :app:testGenericDebugUnitTest --tests '...'
  ```
- **Every test passes** (146 on v1.8). Settings are kept in memory under test (`Kv.store = MemoryStore()` in `DownitTestApplication`), so pages that read `PreferenceUtil` work. Any failure is new and must be fixed.
- **Maven Central answering 429 or 403:** use Google's mirror, `https://maven-central.storage-download.googleapis.com/maven2/`, from an init script in `~/.gradle/init.d/` outside the repo.
- To run the suite faster, pass an init script with `maxParallelForks = 3`. The whole suite then takes about 3 minutes.

## 6. Screenshots: always look before pushing
- **Robolectric env vars** (set these before running the tests in §5):
  - `SCREENSHOT_DIR=<dir>`: where the PNGs are written.
  - `ROBOLECTRIC_DEPS_DIR=<dir>`: a folder holding `android-all-instrumented-15-robolectric-12650502-i7.jar`. Get it from `https://repo1.maven.org/maven2/org/robolectric/android-all-instrumented/15-robolectric-12650502-i7/`.
- **Use `DownitLiveShotTest.kt` for anything animated.** It is built on `createAndroidComposeRule`:
  - `mainClock.autoAdvance = false`, then 60×80 ms steps → `before()` → 60×80 ms;
  - then measure, lay out and draw the decorView at 1080×height into a PNG.
  - It provides Arabic locale, RTL, `LocalIdleRestAfter = Long.MAX_VALUE` and `LocalActivityResultRegistryOwner`.
  - Existing shots: 30–33 Home (idle dark/light, fetching, downloading), 34–37 Downloads (idle dark/light, active, ⋮ menu), 38 About (height 4600), 39–40 share card (collapsed / `initiallyAdvanced = true`, height 3200).
- **Use `PagesShotTest.kt` for inner pages and dialogs** (43–74): each page is drawn as tall as it needs, and `dialog = true` draws the open dialog. Add a shot there for every new page.
- **Old `DownitScreenshotTest.shot()`:** doesn't run animations or effects properly. Use it only for static pages, wrapped in `LocalInspectionMode provides true`. `GridSparks` and `SupportedSites` have preview branches that snap their animations.
- `captureToImage` times out, so don't use it.
- Clicking off-window nodes in tests doesn't work. Add a test-only parameter instead, like `initiallyAdvanced`.
- **The Read tool caches images by path:** save every combined or contact sheet under a NEW filename (`_v2`, `_v3`, …), otherwise you'll see the old image.
- **Before every push:**
  1. Shoot every page you touched.
  2. Look at each one.
  3. Check each point the user asked for.
  4. Send a contact sheet with SendUserFile.

## 7. Done so far (up to v1.8)
- **Design:** Kept 0.7.9 on every screen; Seal's old screens replaced.
- **Share:** the small share window, the only share target. The compact card has hidden advanced options.
- **Download rows and sheets:**
  - IDM-style rows: a type icon, one status line (`45% · 2.1 MB/s · 0:30`), a pause/resume button.
  - The Properties sheet, with refresh link.
- **Download engine:**
  - Real pause/resume for yt-dlp and for direct files.
  - Configurable retries with exponential backoff and jitter.
  - Resume after a reboot or an app update.
  - Notification controls per task, plus a queue summary.
  - Priority.
  - Direct-file engine with parts and Range resume.
  - Per-type folders (an optional setting).
- **Before a download:**
  - Filename template with live preview, and name editing before download.
  - Duplicate detection, free-space check.
  - Link renewal on 403/410, and short/redirected link expansion.
  - Catching a copied link from the clipboard.
- **Download options and maintenance:** subtitles (none / embedded / separate srt), cut a part, file hash check, full JSON backup/restore.
- **History:** search, sort, filters, Today/Earlier grouping, multi-select.
- **Final idle concept:**
  - Home: grid, sparks, a smaller sites fan; the paste→download link box; the compact running card.
  - Downloads: unified header with the ⋮ drop menu (select / sort / view / export / import), an always-visible speed hero with a demo value when idle, the Downloading/Queued split.
- **About:** reorganized.
- **v1.6–1.7:** audit fixes (data safety, download races), Seal leftovers deleted, one version source.
- **v1.8:**
  - Queue reordering by drag, plus "Download next" and "Move to end"; the order survives closing the app.
  - Many more sites: fallbacks for reading a link, the in-app browser, the sites page, pages with several videos.
  - Settings regrouped, backup on its own page, the last raw Material menus and dialogs replaced.

## 8. Still open
1. A review on a real phone. Never tried on a device: the in-app browser catching a video, dragging in the queue, and signing in through the browser.
2. The ⋮ menu has no real backdrop blur. It is near-opaque (93% dark / 95% light) with a shine and shadow, because more transparency hurt readability. Tell the user if they ask for "glass".
3. The user should rotate the signing key before distributing.
4. Merging to `main` makes an official release. Do it only when the user asks.

## 9. Report template (Arabic, short)
- What changed, page by page.
- Shots sent.
- CI status, and the release tag with the APK name.
- «مفيش حاجة اتجربت على موبايل حقيقي».
- Test count and any failure.
- The key reminder when relevant.
