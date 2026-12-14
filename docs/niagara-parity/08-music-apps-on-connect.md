# 08 — Music apps when headphones/speakers connect

**Niagara tier:** Pro ("Plug and play"). Observed: Productivity → *Music Apps* → Pro sheet: "Select your favorite music, podcast, or other apps to automatically appear on the home screen when connecting speakers or headphones."

## Orbit today
None. Now Playing widget exists.

## Scope
- Setting: choose up to N apps (reuse `AppPickerScreen`).
- Detect output device connection with `AudioManager.registerAudioDeviceCallback` (wired, BT A2DP, USB; **no permission** needed) while the launcher process is alive; also a manifest receiver is NOT needed — evaluate on resume (`getDevices(GET_DEVICES_OUTPUTS)`).
- Show the chosen apps as a temporary row above favorites; hide on disconnect or after a timeout setting.
- Pure-Kotlin: device-type → "counts as headphones/speaker" predicate (tests).

## Risks
Launcher may not be resumed when device connects → evaluate on `onResume`/home intent; do not run a foreground service.
