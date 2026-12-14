# 04 — Icon styles ("Anycons") and Icon Assistant

**Niagara tier:** Pro (all of Anycons and Icon Assistant). Default icon free.

## Niagara behaviour
- **Observed list:** Default; Anycons: Material, Sticker, Dots, Outline, Watercolor, Marble, Bright, Stellar, Outline Chroma. Also *Edit Icons Individually*, *Icon Assistant* (toggle), *App icon size* slider, "What are Anycons?".
- **Site:** Anycons = built-in icon sets covering **all** apps by ML categorisation; several packs change shape; Material has colour + line thickness; Sticker has gradients (Coral, Opal); Outline has thickness + optional fill. Icon Assistant = auto-restore, quick-edit, auto-replace (**to verify**).
- *Theme colors* vs *App colors* choice appears on icon styles (Pro).

## Orbit today
Icon pack support (appfilter), per-app overrides (`ICON_OVERRIDES`, icon picker), shape (system/circle/rounded/square), "themed icons" tint, icon size, notification badges.

## Scope (no ML, no network)
1. Rule-based Anycons: map a glyph to each app by category (`ApplicationInfo.category` + package-prefix table + a small keyword table), drawn as vector glyphs (bundle ~40 Material-style vector drawables; licence-check them: Apache-2.0 only).
2. Styles as render pipelines over `AppIcon.kt` rasterisation: *Material* (tinted bg + glyph), *Outline* (stroke, thickness slider), *Dots* (coloured dot), *Marble/Watercolor/Stellar/Bright* (procedural backgrounds via Compose/Canvas shaders — ship 4 max at first).
3. Keep it behind `icon_style` key (DEFAULT = today's behaviour). Bounded bitmap cache must key on style+params.
4. Icon Assistant: lighter version — "suggest a different icon when an app has none"; defer until style engine exists.

## Risks
Largest feature. Perf: icon rasterisation is hot (every list row) — see Recomposition notes. Do styles incrementally: (a) engine + Outline, (b) Material, (c) rest.
