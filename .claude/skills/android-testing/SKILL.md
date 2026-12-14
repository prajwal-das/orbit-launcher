---
name: android-testing
description: Write, run and debug tests for Orbit Launcher - JVM unit tests (JUnit4), UiAutomator instrumented tests, adb/emulator setup, lint. Use when adding or fixing tests, a CI test fails, or you need to verify behaviour on a device.
---

# Testing Orbit Launcher

## Two layers
1. **Unit tests** `app/src/test` - JUnit 4 + `org.json` on the classpath. Framework-free only: no
   `PackageManager`, `ComponentName`, `Context` or Compose (android.jar stubs throw). To test new
   logic, extract it into a plain function/class first (as `HomeLayout`, `ScrubberGeometry`,
   `EntryKeys`, `ReloadOrder` were) and test that. Name files `<Thing>Test.kt`, mirror the package.
   Run: `./gradlew test`, or one class: `./gradlew test --tests 'com.curiouspace.orbit_launcher.data.FolderTest'`.
   Reports: `app/build/reports/tests/testDebugUnitTest/index.html`.
2. **Instrumented** `app/src/androidTest` - UiAutomator black-box tests (`LauncherSmokeTest`,
   `PinShortcutFlowTest`, `PrivateSpaceLauncherTest`, `PrefsForgetTest`). Reuse
   `LauncherTestUtils` (`setAsDefaultHome()`, `goHome()`, which dismisses the welcome dialog);
   resolve the package from the instrumentation, never a literal string. Run:
   `./gradlew connectedDebugAndroidTest` (needs a device).
   CI does **not** run these - say so when reporting results.

## Device setup (this machine)
`adb` is at `/usr/local/share/android-commandlinetools/platform-tools/adb`. At last check there was
no emulator, no system image and no attached device, so instrumented tests could not run. To enable:
```sh
sdkmanager "emulator" "system-images;android-35;google_apis;arm64-v8a"   # use x86_64 on Intel
avdmanager create avd -n orbit35 -k "system-images;android-35;google_apis;arm64-v8a"
emulator -avd orbit35 -no-snapshot &     # API 35 also needed for private-space tests
adb devices                                 # confirm it is listed
```
Only start an emulator or install the APK on a physical phone with the user's go-ahead.
Quick manual check: `./gradlew installDebug`, then `adb shell cmd package set-home-activity
com.curiouspace.orbit_launcher/.MainActivity`, `adb logcat -s AndroidRuntime` for crashes.

## Practice
- A bug fix gets a regression test in the unit layer when the logic can be isolated.
- Gesture/touch changes (edge zone, scrubber, widget tap hand-off) can't be unit tested properly;
  cover the geometry/decision logic in unit tests and verify the rest on a device or say it wasn't.
- Lint is part of the safety net: `./gradlew lint` (report in `app/build/reports/lint-results-*.html`).
  Missing translations are warnings only; don't "fix" them by deleting strings.
- Don't claim UI/behaviour verified without a device run; report exactly what was and wasn't run.
