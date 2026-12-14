---
name: translations
description: Audit, add or update Victoria Launcher translations (values-*/strings.xml, locales_config.xml). Use when adding a language, after adding or changing strings in values/strings.xml, or when asked which translations are behind or broken.
---

# Translations

Rules (from `docs/TRANSLATING.md`): keep every `name=` attribute, keep format markers
(`%1$s`, `%d`) in the same order, write `&amp;` not a bare `&`. A missing string falls back to
English, so lagging translations are fine; broken ones are not.

## Audit

Run `python3 .claude/skills/translations/check_strings.py`. It reports per locale the missing keys,
keys that no longer exist in English, format-marker mismatches, invalid XML, and any `values-*`
directory absent from `locales_config.xml`. Exit 1 means something is broken (not merely behind).
Report the results; do not auto-fill missing strings unless asked.

## After adding/changing English strings

- Changing the *meaning* of an existing string: other locales keep the stale text. Mention which
  locales are affected; do not silently edit languages you cannot verify.
- Renaming/removing a key: remove it from every `values-*/strings.xml` too, then re-run the audit.

## Adding a language

1. Copy `values/strings.xml` to `values-<code>/strings.xml` (region form: `values-pt-rBR`).
2. Translate values only; keep comments/names; preserve plurals quantities needed by that language.
3. Add `<locale android:name="<bcp47>" />` to `app/src/main/res/xml/locales_config.xml`
   (`pt-BR`, not `pt-rBR`) so the in-app language picker offers it.
4. Run the audit, then `./gradlew lint`.
5. Credit goes in the next release changelog (see `/release`), e.g. `• German translation (thanks Name!)`.

Weblate (`.weblate`) tracks `values-*/strings.xml`; don't rename that path.
