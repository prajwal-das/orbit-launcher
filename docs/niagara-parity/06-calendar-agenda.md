# 06 — Calendar agenda and event preview

**Niagara tier:** Pro ("integrated calendar and weather widget").

## Niagara behaviour
- **Observed:** Productivity → *Calendar Agenda* ("Open your calendar agenda by tapping the date"; sheet: **Show date** toggle, **Filter Events** → pick calendars) and *Calendar Preview* toggle ("See upcoming events on your home screen"). Upcoming events also appear inside clock styles.
- **To verify:** agenda UI layout (article 76), default-calendar reset (article 112), permission prompt text.

## Orbit today
Nothing calendar-related.

## Scope
1. `READ_CALENDAR` optional runtime permission, requested when the toggle is first enabled.
2. `CalendarRepository` (CalendarContract.Instances for next N days; filter by calendar ids; all-day handling; pure-Kotlin grouping/format function for tests).
3. Home "next event" line under the date (doc 03 clock block) — one line, tappable.
4. Agenda screen/sheet: today + upcoming grouped by day, tap event → `ACTION_VIEW` on its URI; tap date on home opens it.
5. Settings: show date, preview toggle, calendar filter list, days ahead.

## Privacy
Read-only, on demand, not stored; no account access beyond the system provider. Add to permission table.

## Depends
Best after 03 (clock block). Can ship earlier as an agenda sheet opened from the date.

## Status
**Done** (device-verified on the API 35 emulator). `data/CalendarAgenda.kt` (pure grouping, next-event,
calendar filter; unit-tested in `CalendarAgendaTest`), `data/CalendarRepository.kt` (Instances query,
on demand, nothing stored; reuses `ClockWidgetAgenda` for the permission check and calendar list),
`ui/home/AgendaSheet.kt` (bottom sheet, grouped by day, tap event → `ACTION_VIEW`), next-event line and
date tap in `ClockBlock`, `ui/settings/CalendarSettings.kt` (agenda switch, preview switch, days ahead
3/7/14/30, per-calendar filter). Both switches request `READ_CALENDAR` on first enable and show off if it
is later revoked; with it revoked the date opens the calendar app as before. The preview line follows the
theme font (checked with Serif). Prefs: `calendar_agenda`, `calendar_preview`, `calendar_hidden_ids`,
`calendar_days` (all new keys, off by default).

Deliberately not here: a separate "events" clock style (the line is an option on every style that shows
a date area), and the preview is not per-theme (it is permission-bound, not a look).
