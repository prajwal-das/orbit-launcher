# 05 — Smart Search (apps, contacts, web, more)

**Niagara tier:** Free/Pro **not verified** (help article 90 "Mastering The Search & Notification Gesture" and 111 not read).

## Niagara behaviour
- **Observed:** Settings → Productivity → Smart Search: "Apps, contacts, and web in one place" (sub-screen not opened — **To verify** options). Swipe-down gesture is search/notification gesture (configurable). Hidden apps can be excluded from search.

## Orbit today
App-list search bar (top/bottom), search finds hidden apps option, nicknames, web-search row when no match, "Swipe up opens the search", auto-keyboard.

## Scope
- Contacts: `READ_CONTACTS` runtime permission, **optional**, asked only when the user enables the setting; query `ContactsContract` live (no copying/storing).
- Settings/Actions results: static list of system settings intents + calculator (pure-Kotlin expression evaluator, unit-tested).
- Result ordering, section headers, per-source toggles in settings. Web search stays an Intent (no network from the app).
- Pure-Kotlin ranking function (prefix > word-start > substring; recent/frequent boost) with tests.

## Privacy
Contacts never leave the device, never persisted; permission denial must degrade silently. Update the permissions table in ARCHITECTURE.md.

## Status
**Done.** Device-verified on the emulator: calculator (`2+3*4` → 14, tap copies), system-settings results
(`wifi` → Wi-Fi, opens the Wi-Fi screen), contacts (permission asked only when the switch is flipped;
denial leaves it off with a note; granted → live results, tap opens the contact; revoking the permission
afterwards shows no contacts and no crash). Unit tests: `SearchExtrasTest` (evaluator, ranking, usage tie-break).

Where: `data/SearchExtras.kt` (pure: `evalExpression`, `rankMatches`, `SystemSetting`, `boostByUse`),
`ui/applist/SearchExtras.kt` (result rows, live contact query), `ui/settings/SearchExtrasSettings.kt`
(three switches under Settings → App list → Also search). Apps are now ordered by match quality first and
launch count second. Web search is unchanged (an Intent). Results need the app-list search bar to be on.
`READ_CONTACTS` is documented in the ARCHITECTURE permissions table.

Not verified: Niagara's own Smart Search sub-screen was not opened, so its exact options are unknown.
