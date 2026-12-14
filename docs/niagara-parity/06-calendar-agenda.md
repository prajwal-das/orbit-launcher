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
