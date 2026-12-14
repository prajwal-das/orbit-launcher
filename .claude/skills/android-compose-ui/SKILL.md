---
name: android-compose-ui
description: UI/UX guidance for Victoria Launcher's Compose screens - minimal list-based home, A-Z scrubber, settings, dialogs, theming over the wallpaper, accessibility, motion. Use when designing or changing any screen, dialog, setting row, layout, animation or colour.
---

# Compose UI/UX for Victoria Launcher

Product character: a minimal, list-based home screen that starts nearly empty; everything on it is
put there by the user. Prefer removing UI to adding it. New behaviour is a setting (with a sensible
default), reachable from the Settings search box, not a new always-visible control.

## Project facts that shape UI
- The window is transparent over the system wallpaper (`windowShowWallpaper`); "dim wallpaper" is a
  scrim `Box`. Text colour is wallpaper-aware (`ui/theme/ContentColor.kt`); never hardcode white/black
  text on the home screen. System-bar icon colour follows the text colour (`VictoriaNavHost`); leave
  the navigation bar's own appearance alone (recent regression, #232).
- Edge insets: use `ui/common/TopInsets.kt` and existing inset handling; the app draws edge-to-edge.
- Settings rows, pickers, dialogs already exist (`ui/settings`, `ui/common`). Reuse them and
  `ReorderableRows` before building new ones; copy the nearest existing screen's structure.
- Long-press menus use `TouchAnchoredMenu` + `recordTouchPosition` (placed at the finger).
- Edit-layout mode exposes steppers/drag handles for every spacing - new home elements need the same.

## Rules
- Strings: `stringResource(R.string...)` always; text must tolerate ~40% longer translations (German,
  Russian) - no fixed widths, allow wrap/ellipsis deliberately.
- Touch targets >= 48dp; add `contentDescription` for icon-only controls (null only if decorative);
  keep order/semantics sensible for TalkBack. Respect system font scale - use `sp`, test at 1.3x.
- Respect "remove animations": gate non-essential motion on the system animator scale; keep motion
  short (150-300 ms), purposeful and interruptible. Haptics go through `service/HapticUtil` so the
  user's setting is honoured.
- Colour: use `MaterialTheme` roles; check contrast over both a light and a dark wallpaper.
- Performance in the scrubber/list: no per-pointer-move recomposition of many nodes; read fast-changing
  state in `graphicsLayer`/draw lambdas or via `ScrubState` (see docs/ARCHITECTURE.md).
- Lists: stable `key`s (the persisted component key), no heavy work in composition; icons come from
  the bounded cache in `ui/common/AppIcon.kt`.
- Add `@Preview`s only if cheap; the project has no screenshot tests.

## Verifying a UI change
Compile (`./gradlew assembleDebug`), then if a device/emulator exists install and look at it at
default and large font size, light and dark wallpaper, and with a long-language locale. If none
is available, say so rather than claiming the UI was verified.
