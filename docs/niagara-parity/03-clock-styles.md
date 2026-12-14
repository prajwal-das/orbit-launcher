# 03 — Home clock styles, date line, battery, replace clock with widget

**Niagara tier:** clock styles Pro ("a wide variety of looks", count not stated; the grid showed ≥12 tiles with time/date/battery/weather/events variants); basic clock Free; *Replace clock with widget* tier unconfirmed.

## Niagara behaviour
- **Observed:** Clock Style grid (Pro-gated). Styles seen: left big time, date-only, centred thin time, dotted-digit time; all show "Thu, Aug 30 · 100%" (date + battery). Setting *Show Battery Percentage* (Productivity → Advanced). Tapping the date opens the calendar agenda (doc 06); tapping weather opens forecast (doc 13).
- **Site:** Settings → Productivity → Add Custom Widget, then long-press the widget → "Replace clock with widget". The clock can be moved ("Move Widget").

## Orbit today
A clock *widget* exists (`widget/`) with battery size/opacity/gap options and font handling; home layout has widget slot and padding controls. No built-in "clock block" with styles.

## Scope
1. Define `ClockStyle` enum + a pure-Kotlin spec (alignment, digit size, weight, separator, date/battery layout, 24h) → 8–10 styles drawn in Compose (no fonts bundled; use theme font; one style uses a monospace/dotted look via text only).
2. Home "clock block" composable replacing the current top widget slot content when `clock_style != WIDGET`; keep widget slot for custom widgets (existing).
3. Settings: style grid with live previews (reuse theme preview), show date, show battery %, 12/24h override.
4. Per-theme field in `ThemeDef`.

## Notes
Must respect widget slot geometry and the A-Z "clear of widgets" logic (ARCHITECTURE.md → widgets). Tap actions: date → doc 06 intent, clock → default clock app (`AlarmClock.ACTION_SHOW_ALARMS`).

## Acceptance
Each style renders at largest font scale without clipping; battery updates via `ACTION_BATTERY_CHANGED` sticky receiver (no permission); switching to WIDGET restores today's behaviour exactly.

## Status
**Done** (uncommitted). Verified on the emulator: style picker with live previews, big-left and dotted
on the home screen, ticking time, clock clear of the status bar, tap time → alarms app, long-press →
"Replace clock with widget" (sets style to None and opens the widget picker) / "Home clock" settings,
font scale 2.0 (dotted, the widest) without clipping. Unit tests and lint pass; clean build launches,
VerifyError 0.

`ClockStyle` (8 styles + WIDGET = off) and pure `ClockSpec` in `data/ClockStyle.kt`; `ClockBlock` in
`ui/home` is a home row with layout token `clock` (`HomeLayout.withClock` puts it first for layouts
stored before it existed); settings in `ui/settings/ClockSettings.kt` read prefs themselves to avoid
growing `SettingsScreen`/`HomeRoute` parameters. Per-theme via `ThemePreset.clockStyle`. Tap date →
calendar (doc 06 replaces it with the agenda).

Deliberately not here: weather variants (blocked, doc 13: no INTERNET) and an events variant (needs
the calendar agenda from doc 06, which will add it as a style). The "dotted" look is text-only
(monospace, wide tracking, dot separator) as the Scope asked, not a dot-matrix font.
