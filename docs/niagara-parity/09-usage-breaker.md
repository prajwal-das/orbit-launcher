# 09 — Usage Breaker

**Niagara tier:** Pro. Observed: *Usage Breaker* toggle; screen "Reminds you to take breaks from apps you use more than you like" → **Select Leisure Apps** ("0 selected").
**Site (verified):** notifications after continuous use of the same app of 5, 10, 20, 30, 45, 60, 90, 120, 180, 240 minutes; short breaks do not reset the timer; does not block apps; Android 9+; needs Usage access (special app access). Suggested defaults: Facebook, Instagram, TikTok, Reddit, Twitter, YouTube.

## Orbit today
None.

## Scope
1. Usage access permission flow (`ACTION_USAGE_ACCESS_SETTINGS` for the package; explain; detect grant via `AppOpsManager`). Add to permission table.
2. Selected-apps set (new key), interval choice (the 10 presets above).
3. Detection without a service: `UsageStatsManager.queryEvents` evaluated when the launcher resumes and via an exact-ish `WorkManager`/`AlarmManager` check while a leisure app is foreground. Prefer a single inexact alarm scheduled at launch time of a leisure app (launcher sees the launch) → `setWindow`.
4. Notification channel + `POST_NOTIFICATIONS` (API 33+, optional, requested on enable).
5. Pure-Kotlin: given events → continuous-session minutes with the "short breaks don't reset" rule (needs a gap threshold; **decide & document**) with thorough unit tests.

## Risks
Battery / background limits; keep it event-driven.
