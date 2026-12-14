# Orbit Launcher

Open-source Android home-screen launcher (a Niagara Launcher alternative). Single module `:app`,
Kotlin + Jetpack Compose + Material3, `minSdk 26`, `compileSdk/targetSdk 35`, package
`com.curiouspace.orbit_launcher`. GPL-3.0-or-later. No INTERNET permission, no analytics, no accounts —
never add anything that changes that.

Read `docs/ARCHITECTURE.md` before touching gestures, the A-Z scrubber, widgets or the app-list
overlay: much of it looks wrong until you know the constraint behind it, and those constraints are
documented there. If you change one, update its comment and the doc in the same change.

## Niagara parity work

Feature work follows `docs/niagara-parity/00-README.md` (constraints, order, status table); each
feature has its own doc there. Read the README and only the doc for the feature you are on.

## Commands

```sh
./gradlew test               # JVM unit tests (framework-free logic only) — also runs in CI
./gradlew lint               # Android lint — runs in CI
./gradlew assembleDebug      # app/build/outputs/apk/debug/
./gradlew connectedDebugAndroidTest   # instrumented tests; needs a device/emulator
./gradlew test --tests 'com.curiouspace.orbit_launcher.data.FolderTest'   # a single class
```

CI (`.github/workflows/build.yml`) runs test, lint, assembleDebug on every PR. Run test + lint
locally before proposing a change.

Environment: JDK 17 is what CI and the project target; the machine default may be newer, which
works. The SDK is at `/usr/local/share/android-commandlinetools` (`ANDROID_HOME` is set); if Gradle
cannot find it, create an untracked `local.properties` with `sdk.dir=...`.

## Layout

- `data/` — `Prefs.kt` (DataStore: every setting, favorites, hidden apps), `AppRepository`,
  `IconPackRepository`, `Folder`, private-space and export/salvage logic. Persisted keys
  (e.g. `AppInfo.key`, favorites tokens) are user data: changing their format needs a migration.
- `ui/home`, `ui/applist`, `ui/settings`, `ui/common`, `ui/theme` — Compose screens.
  `OrbitNavHost.kt` collects settings once and hosts the nav graph.
- `widget/` (clock widget, widget host/picker), `media/` (Now Playing), `service/` (accessibility,
  haptics, status bar).
- `app/src/test` — pure-JVM tests. `app/src/androidTest` — UiAutomator smoke tests that need a device.
- `app/src/main/res/values*/strings.xml` — all user text; `fastlane/metadata/` — F-Droid listing and
  per-release changelogs (`changelogs/<versionCode>.txt`).

## Conventions

- Every source file starts with `// SPDX-License-Identifier: GPL-3.0-or-later`.
- `kotlin.code.style=official`. Match surrounding code; do not reformat files you only partly touch.
- Comments explain *why* (the constraint), not *what*. Keep that voice.
- User-facing text goes in `values/strings.xml`, never hardcoded. Other locales may lag; missing
  translations fall back to English and are a lint *warning*, not an error. Use `/translations`.
- Keep unit tests framework-free (no `PackageManager`/`ComponentName`/Compose); put logic you want
  tested in plain Kotlin functions, as the existing tests do.
- Never commit `keystore.properties`, `*.jks`/`*.keystore`, or `local.properties`.
- Commits: short imperative subject, PR number in parens when merged (`Fix X (#123)`). Releases are
  their own commit, `Release X.Y.Z` — use `/release`.
- `app/build.gradle.kts` has duplicated `testInstrumentationRunner` and `androidTestImplementation`
  blocks; harmless, but don't copy the pattern.

## Releasing

Tag `v*` triggers `release.yml`: tests, sign with secrets, publish APK using
`changelogs/<versionCode>.txt` as notes. The release commit bumps `versionCode` + `versionName` and
adds that changelog. F-Droid reads the same changelog. See `/release`.
