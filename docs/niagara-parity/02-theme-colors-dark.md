# 02 — Accent colour and dark/light override

**Niagara tier:** Free (colour picker partly) — **Inferred**; "Theme colors" icon style is Pro. **Depends on:** 01.

## Niagara behaviour
- **Observed:** Theme Colour sheet: row "Wallpaper and System" (5 swatches derived from wallpaper/Material You) and "Standard" (9 colours: grey, red, orange, yellow, green, teal, blue, indigo, magenta). Global setting *Dark Theme* → "Based on Device Theme and Wallpaper" (opens sub-choices; **to verify** the options).
- The accent tints icons (themed), the wave-alphabet highlight and UI chrome.

## Orbit today
`OrbitTheme` uses dynamic Material You (API 31+) or a fixed teal palette; no user choice. Settings/dialogs follow the system dark mode.

## Scope
- New keys `accent_color` (ARGB Int, absent = system) and `dark_mode` (SYSTEM/LIGHT/DARK).
- Swatch picker (system + 9 standard + existing `ColorPickerDialog` for custom).
- Apply accent in `OrbitTheme` (build a scheme from the seed; minSdk 26 has no dynamic colour — generate with a small tonal-palette function in plain Kotlin and unit-test it) and to themed icons / scrub bubble.
- `dark_mode` overrides `isSystemInDarkTheme()` in `OrbitTheme` for the launcher's own screens.
- Becomes per-theme fields in doc 01's `ThemeDef` (accent) while dark mode stays global.

## Acceptance
Accent change recolours Settings, scrub bubble, themed icons immediately; DARK forces dark while device is light; default (absent) behaves exactly as today.

## Risks
Contrast: reuse `ContentColor.kt` luminance logic. Touches `Theme.kt` which every screen uses — recomposition: pass colours through the existing single collection in `OrbitNavHost`.
