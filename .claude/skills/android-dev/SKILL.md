---
name: android-dev
description: Android/Kotlin development conventions and gotchas for Orbit Launcher - launcher role, PackageManager/LauncherApps, work and private-space profiles, widgets, DataStore prefs, permissions, minSdk 26 compatibility, R8, F-Droid constraints. Use when writing or changing non-UI Android code or the manifest.
---

# Android development for Orbit Launcher

Targets: `minSdk 26`, `compileSdk/targetSdk 35`, Kotlin 2.0.20, AGP 8.5.2, Compose BOM 2024.09.02,
JDK 17 bytecode. Dependencies are deliberately few; adding one needs a reason (APK size, F-Droid).

## Hard constraints
- **No network, no analytics, no Google proprietary libs.** No `INTERNET`; F-Droid builds from source
  and rejects dependency-info blobs (already stripped in `build.gradle.kts`) and non-free deps.
- New permission or manifest component => justify it in the table in `docs/ARCHITECTURE.md`.
- Anything above API 26 must be guarded (`Build.VERSION.SDK_INT >= ...`) with a working fallback.
  Private space is API 35 and needs the app to be the default home; work profiles use `UserHandle`.
- **Persisted data is user data.** Favorites tokens, folder JSON, `AppInfo.key`, Prefs keys: change
  only with a backward-compatible read or migration. Keep `PrefsSalvage` / export-import round-trips
  working. Android backup deliberately skips this app (`backup_rules.xml`, `data_extraction_rules.xml`);
  don't loosen that - exports name every arranged app, private spaces included.
- Release builds use R8 with resource shrinking: anything loaded by reflection (the pre-Android-12
  status-bar fallback, icon-pack parsing) needs a rule in `app/proguard-rules.pro`. Check with
  `./gradlew assembleRelease` when touching reflection.
- Unit-testable logic should live in framework-free Kotlin (see the existing `*Test.kt` files).

## Habits
- Work off the main thread for `PackageManager`/icon/IO; use coroutines already in `OrbitApp`/repos.
  `Prefs` is the single source of truth (DataStore); settings are collected once in `OrbitNavHost`.
- Widgets: `AppWidgetHost` works without `BIND_APPWIDGET` only while we are the default home. Keep
  hosted widget views laid out; wrap in `LongPressFrameLayout`.
- Services: accessibility service must keep ignoring events and reading nothing; notification listener
  stays opt-in.
- Startup matters: `app/src/main/baseline-prof.txt` exists; avoid heavy work in `Application.onCreate`.
- Match local style; every new file gets the SPDX header; comments explain the constraint.

## Traps found so far
- `HomeRoute` is so large that D8 can emit a register move ART rejects (`VerifyError` at launch,
  clean builds only, depends on the resource set). Keep it from growing: put new logic in
  separate composables/functions (see `FolderDialogs`, `rememberAppListModels`). After changes, do
  `./gradlew clean installDebug`, launch, and check `adb logcat -d | grep -c VerifyError` is 0.
- Anything that changes icon shape/tint must call `clearIconCache()` after writing prefs, or old
  icons stay on screen.
- `InputStream.readNBytes` is API 33 (lint error at minSdk 26); use `readBytes()`.
- Test one class with `./gradlew :app:testDebugUnitTest --tests '*Name'` (`test --tests` fails).
- `.github/workflows/release-apk.yml` builds a signed test APK on every code push to `main`
  (artifact only, kept 14 days); `release.yml` is the real tag-triggered release.

## Before finishing
`./gradlew test lint assembleDebug` (what CI runs). Report failures verbatim.
