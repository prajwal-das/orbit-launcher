# Niagara parity plan

Goal: bring Orbit Launcher to feature parity with Niagara Launcher where it fits Orbit's rules
(open source, **no INTERNET permission, no analytics, no accounts** — see `CLAUDE.md`). One doc per
feature, one Claude session per doc, so a session loads only what it needs.

## How the evidence was gathered
Niagara Launcher v1.16.41 (free tier) on an API 35 emulator, driven with adb and read from
screenshots and `uiautomator` dumps. Every doc marks claims as **Observed** (seen on screen),
**Inferred** (from a Pro paywall description or a setting's subtitle) or **To verify** (never
opened). Treat Inferred / To verify as hypotheses: the first step of that feature's session is to
confirm them (Niagara is still installed on the emulator, `bitpit.launcher`; it is *not* the
default home app — cancel the default-launcher prompt).

## Constraints every session must respect
1. **Never add `INTERNET`**, analytics or accounts. This kills Niagara's Weather and Community
   Themes as designed — see `13-weather.md` and `01-theme-editor.md`.
2. **Launch-crash guard (00-A, fixed).** `HomeRouteKt.HomeRoute` is so large that AGP 8.5.2's
   bundled D8 could emit a register move the ART verifier rejects (`VerifyError` at launch on API 35,
   seen in *clean* builds only after strings were added). Fixed by pinning a newer R8/D8 in the root
   `build.gradle.kts`. After any change that touches `strings.xml`, still do a **clean** debug build,
   launch it, and check `adb logcat -d | grep -c VerifyError` is 0. Do not grow `HomeRoute` further.
3. Read `docs/ARCHITECTURE.md` before touching gestures, the A-Z scrubber, widgets or the app list.
4. Persisted keys are user data (`CLAUDE.md`): new keys are fine, changing an existing format needs
   a migration. Prefer new keys over reshaping old ones.
5. Unit tests stay framework-free; put logic in plain Kotlin. Run `./gradlew test lint` before
   proposing a change. Sort-order of translations: new English strings only, then `/translations`.
6. **Account for the theme.** Anything drawn on the home screen or app list inherits the ambient
   `LocalTextStyle` (merge into it, never replace it with a bare `TextStyle`: that is where the theme
   font and text shadow arrive) and draws in the home `contentColor`. A feature with look settings
   joins `ThemePreset`/`ThemeDef` (new optional JSON key with a default), `Prefs.applyTheme`, `sameLook`,
   the theme editor tab and `ThemePreviewCard`. Verify with a non-default theme (Serif + shadow), not
   just Orbit.
7. Every file starts with `// SPDX-License-Identifier: GPL-3.0-or-later`.
8. Settings rows follow the Niagara look: give each `SettingsEntry` an `icon` (use `iconTop = true` for tall rows like pickers), keep groups flat under an accent `SectionLabel`, and use `orbitSwitchColors()` for switches.

## Status and order
Order = value ÷ effort, respecting dependencies. Effort: S ≈ a session, M ≈ 1–2, L ≈ 3+.

| # | Doc | Feature | Niagara tier | Orbit today | Effort | Depends on |
|---|-----|---------|--------------|-------------|--------|-----------|
| 00-A | (below) | Fix VerifyError in `HomeRoute` | — | **done** (R8 pin) | S | — |
| 01 | `01-theme-editor.md` | Theme editor, My Themes, import/export | Pro (edit, >3 themes) | **partly done**: presets + My Themes (save/rename/delete/export/import); editor tabs done, no from-scratch Create | M | — |
| 02 | `02-theme-colors-dark.md` | Accent colour + dark/light override | Free/Pro mix | **done** (uncommitted) | S | 01 |
| 03 | `03-clock-styles.md` | Home clock styles, date, battery | Pro (styles) | **done** (device-verified): 8 styles, date/battery/12-24h, per-theme, replace-with-widget; events variant → 06 | M | 01 |
| 05 | `05-smart-search.md` | Apps + contacts + settings + web | unverified | **done**: + contacts, system settings, calculator, usage-ranked apps | M | — |
| 06 | `06-calendar-agenda.md` | Date tap → agenda, event preview | Pro | **done** (device-verified) | M | — |
| 07 | `07-notifications-reply.md` | Read & reply from home | Free (reply) | **done** (device-verified with a probe app) | M | — |
| 08 | `08-music-apps-on-connect.md` | Music apps on headphone connect | Pro | none | S–M | — |
| 09 | `09-usage-breaker.md` | Break reminders for leisure apps | Pro | none | M | — |
| 15 | `15-widget-stacks.md` | Widget stacks, custom/move widget | Pro (stacks) | mostly covered | S | — |
| 12 | `12-quick-actions-button.md` | Niagara Button | Free + Pro extras | corner button exists | S | verify first |
| 04 | `04-icon-styles.md` | Anycons (9 styles), Icon Assistant | Pro | tint + shape + packs | L | 01 |
| 10 | `10-popups.md` | Pop-ups (rich folders) | Free basic / Pro rich | folders + shortcut swipe | L | 07, 15 |
| 11 | `11-notification-summary.md` | Batch non-urgent notifications | unstated | none | L | 07 |
| 13 | `13-weather.md` | Weather | Pro | none | — | **blocked: no INTERNET** |
| 14 | `14-already-covered.md` | Already in Orbit (verify only) | mixed | yes | — | — |

**Pro is only a licensing gate in Niagara.** Orbit is free and GPL, so everything Pro is in scope
except where it needs the network. Suggested order (rows above are in that order): foundation and
cheap wins first (00-A, 01, 02, 03), then permission-light productivity (05–09, 15, 12), then the
large builds (04, 10, 11). Doc numbers are stable ids, not the order.

Sources: Niagara help centre and pricing pages (public), Niagara 1.16.41 on the emulator, and a
subagent's report of the public pages. Articles not read: calendar (76, 112), weather (105), media
widget (11), search/notification gesture (90), hidden apps in search (111), Icon Assistant (130),
move clock (156), double tap to sleep (19), custom fonts (79), theme sharing (193).

### 00-A. VerifyError in HomeRoute — split further, still watch it
The R8 pin alone did not hold: after adding strings for doc 01 a clean build failed again on the same `WindowInsets` register move. Moving the gesture-inset read out of `HomeRoute` (`gestureInsetDp`) made it launch. Then split `HomeRoute` (1401 → 1219 lines): app-list model building is `rememberAppListModels` (`HomeListModels.kt`) and the folder dialogs are `FolderDialogs` (`FolderDialogs.kt`). A clean build with 40 extra throwaway strings also launches. Not proven fixed (the compiler bug is not understood), so keep doing a clean build + launch + `VerifyError` check; the remaining body is still one large function (gestures, edge zones, overlay) and could be split further.

(original notes:)
Root cause: D8 (bundled with AGP 8.5.2) miscompiles the very large `HomeRoute` composable
(`copy1 v7<-v299`, a >256-register method). Not caused by app logic: clean builds with an unchanged
`HomeRoute` crashed or not depending only on the resource set. Fix: `buildscript` classpath
`com.android.tools:r8:8.7.18` in `build.gradle.kts`. Verified: the failing clean build now launches,
an arbitrary extra string also launches (clean build), release (R8) assembles, unit tests pass.
Follow-up (optional, not required): split `HomeRoute` into smaller composables so it doesn't depend
on the compiler, and drop the pin when AGP is upgraded past 8.7.

## Session prompt template
> Read `CLAUDE.md`, `docs/ARCHITECTURE.md`, `docs/niagara-parity/00-README.md` (constraints) and
> `docs/niagara-parity/NN-name.md`. First confirm the doc's *Inferred / To verify* items on the
> emulator and amend the doc. Then implement the *Scope* section only, run `./gradlew test lint`,
> install and launch the debug build, check `VerifyError` count, then update the status table row
> and the doc's *Status* line. Finish every Scope item and verify it on the device, then commit and push to main before starting the next feature.
