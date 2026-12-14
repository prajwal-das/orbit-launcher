# 01 — Theme editor, My Themes, import/export

**Niagara tier:** 3 ready-made themes Free, "over 18" Pro; editing a theme's icons/fonts/clock is Pro; community themes Pro.
**Status:** presets (7) plus My Themes done, uncommitted: `ThemeDef.kt` (JSON in one key, `saved_themes`; `.orbittheme.json` files with a marker and version, unknown/missing fields tolerated, custom font and custom text colour never exported), `ThemesScreen` is one carousel of built-in then saved themes with Save current look / Rename / Export / Delete / Import, `ThemeDefTest`. Editor done: `ThemeEditorScreen` (route `themes/edit`, opened from the hub's Edit) edits the live look with a preview and Icons / Font / Colours / More tabs, and Save as theme. Theme apply and the editor now clear the icon cache (previously a preset changing shape/tint could leave stale icons). Not done: a from-scratch Create flow, per-theme vs global field split beyond what `applyTheme` writes. Not exercised by hand on the emulator: only clean-build launch, no VerifyError, tests and lint.

## Niagara behaviour
- **Observed:** Settings → Themes is a hub: *Create Theme* ("from scratch"), *Edit Current Theme*, *My Themes* ("custom creations and imported themes"), *Ready-Made Themes*, *Community Themes*. Ready-made = swipeable carousel of live previews + "Apply theme". Editor = live phone preview with 5 bottom tabs: App icons, Clock style, Font, Theme colour, Global settings, and a ✓ to save.
- Font tab: built-in fonts + "See All", Add Font (custom file), Font Size, Text colour.
- Global settings are **not per theme**: Dark theme, Hide status bar, Hide wave alphabet, Hide favorite labels, Dim wallpaper.
- **Inferred (site):** community themes are `.nlt` files shared on Discord, opened with the launcher.
- **To verify:** the Create Theme flow, My Themes list actions (rename/delete/share), whether a theme carries a wallpaper.

## Orbit today
Presets write existing keys via `Prefs.applyTheme`. Fonts, shape, text colour, shadow, dim, scrub style all exist as individual settings.

## Scope
1. Theme model v2: `ThemeDef(id, name, fields…)` persisted as JSON in ONE new DataStore key (`saved_themes`); built-in presets stay in code. New fields come from docs 02–04 later (design the JSON with optional fields + defaults so old files still load).
2. Hub screen: Edit Current Theme, My Themes, Ready-Made (existing carousel). **No** Community entry (no network) — replace with "Import theme file".
3. Editor screen: live preview card (reuse `ThemePreviewCard`) + tabs Icons / Font / Colours / More, each reusing existing setting rows; "Save as theme" names and stores the current look.
4. My Themes: list, apply, rename, delete, export, import (SAF file picker; `.orbittheme` JSON, version field, ignore unknown keys, never store file paths for custom fonts — embed nothing, fall back to default).
5. Distinguish per-theme fields (font, icon shape/tint, text colour, shadow, accent) from global settings (status bar, dim, labels).

## Privacy / permissions
None new. Import/export via the system file picker only.

## Files
`data/ThemePreset.kt` (→ `ThemeDef`), `data/Prefs.kt` (key + flow + setters), `ui/settings/Themes*.kt`, `OrbitNavHost.kt` routes `themes`, `themes/edit`, `themes/mine`.

## Acceptance
Save → relaunch → still in My Themes; apply restores every field; importing a file with unknown fields loads; malformed file shows an error and changes nothing. Unit tests for JSON round-trip + forward-compat (`ThemeDefTest`).

## Risks
Normal string names are fine again (00-A fixed). Custom-font path is device-specific: exclude from export.

## Wallpaper per theme (added 2026-12-14)
A theme can carry a wallpaper. Editor → More → Wallpaper → Choose image (system photo picker, no
storage permission). The image is copied, scaled to screen size, into `files/theme-wallpapers/` and set
as the system home wallpaper at once (lock screen untouched); applying a saved theme that has one sets it
again, and "Save as theme" attaches the current one. A theme without a wallpaper leaves the wallpaper
alone. Pieces: `ThemePreset.wallpaper` (file name; not part of `sameLook`), `data/ThemeWallpaper.kt`
(import/apply/delete, name check), live pref `theme_wallpaper` written by `applyTheme`, `SET_WALLPAPER`
(normal permission, no prompt; in the ARCHITECTURE.md table). Exported theme files never carry it (the
file exists on one device only, like a custom font) and an imported file cannot name one. A stored name
must match `wp-…jpg` so it cannot point outside the folder. Deleting a theme or removing the image
deletes the file unless another theme or the live look still uses it.
Verified on the emulator: pick, set (real home screen shows it), save as theme, apply again (wallpaper id
changed). Not done: showing the image in the theme preview card, and a lock-screen option.
