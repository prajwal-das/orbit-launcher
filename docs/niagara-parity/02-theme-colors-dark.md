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

## Status
Done, uncommitted. Keys `accent_color` (Int, absent = system) and `dark_mode` (SYSTEM/LIGHT/DARK, global). `ui/theme/AccentPalette.kt` builds primary/container roles from the seed (hue + bounded saturation at fixed tones, moving the primary until text on it reaches 4.5:1; `AccentPaletteTest`). `OrbitTheme` applies it, so themed icons, badges and settings recolour through the existing colour scheme. Accent is a per-theme field (`ThemePreset.accent`, saved/exported in `ThemeDef`); dark mode is not. UI lives in the editor's Colours tab (System, 9 standard swatches, Custom via `ColorPickerDialog`, dark-mode chips). Not exercised by hand on the emulator (launch + tests + lint only); "Wallpaper and System" swatch row not built; the Dark Theme sub-choices in Niagara still unverified.
