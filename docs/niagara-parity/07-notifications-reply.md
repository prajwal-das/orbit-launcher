# 07 — Home-screen notifications: read and reply

**Niagara tier:** "reply from home screen" listed **Free**; full notifications inside pop-ups is Pro.

## Niagara behaviour
- **Observed:** Productivity → *Home Screen Notifications* ("Read and reply to messages right from your home screen"), toggle → needs notification-listener access (Enable / Keep Disabled sheet). Red dot badges on favorites (seen in the intro art).
- **Site:** free pop-ups "check an app's notifications and launch its shortcuts"; Pro pop-ups show full notifications.
- **To verify:** reply UI (inline field? bubble?), grouping, dismiss/clear, which apps support it.

## Orbit today
Notification listener exists (Now Playing); badges (count) and notification *text previews* under app name already implemented (settings `notification_*`). No reply.

## Scope
1. Reuse the listener's active notifications; for those with `Notification.Action` carrying `RemoteInput` (messaging), show a reply field in the preview/pop-up row; send via `RemoteInput.addResultsToIntent` + `PendingIntent.send`.
2. Dismiss (`cancelNotification`) and open-conversation actions.
3. Hard rule: never persist notification content; hold only in memory while the listener is connected (privacy note in ARCHITECTURE.md).
4. Pure-Kotlin: choose the reply action, group by conversation (tests).

## Risks
PendingIntent mutability/flags on Android 12+; listener rebinding; RemoteInput on work-profile notifications — test the profile case.

## Status
**Done** (device-verified on the API 35 emulator with a probe app posting a `RemoteInput` notification).
Long-press a home notification line (previews on) → inline reply box in the theme font; the keyboard's
Send key sends it through the app's own reply action (`RemoteInput.addResultsToIntent` +
`PendingIntent.send`), and the app received the typed text. Existing tap-to-open and swipe-to-dismiss are
unchanged. `data/NotificationReply.kt` holds the pure parts (pick the reply action: reply semantic first,
else first free-form input; collapse to the newest line per conversation; trim the text) with unit tests.
`ReplyTarget` rides on `NotificationLine` in memory only; ARCHITECTURE.md's permission table says so.
Setting: Notifications → "Reply from home screen" (default on, shown with previews).

Decisions: there is **no on-screen Send button**. At the right edge it sits under the strip that opens
the app list (tapping it opened the list), and that strip's width is user-set up to 96dp, so no fixed
padding is safe; the keyboard's Send key does it. Not tested: a work-profile notification (the listener
sees them but no work profile was set up), and a real messaging app's reply (only the probe).
