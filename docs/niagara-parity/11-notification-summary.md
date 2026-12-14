# 11 — Notification Summary

**Niagara tier:** not stated (free setting seen). **Observed:** screen text: "experimental feature of the Digital Wellbeing Initiative…", "Reduce interruptions — receive non-urgent notifications in batches approximately every six hours", "…Without missing out — calls, alarms, and other urgent notifications are always delivered immediately". Needs notification access.

## Orbit today
None. **Scope (low priority):** listener snoozes/collects non-urgent (low-importance, non-call/alarm/message-category) notifications and re-posts a digest every N hours; user-configurable window; exclusions list. Requires care: never lose notifications (store only in memory + digest re-post cannot recreate content from a cancelled notification) — **decision needed:** use `snoozeNotification` (system keeps them) rather than cancel; digest via a summary notification. Depends on 07.
