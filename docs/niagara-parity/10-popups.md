# 10 — Pop-ups (rich folders)

**Niagara tier (verified, help FAQ):** Free: basic pop-up folders (apps+shortcuts), basic app pop-ups (an app's notifications + shortcuts). **Pro:** customizable app pop-ups used like folders; widgets and widget stacks inside pop-ups; pop-up folders in the app list; open pop-ups with the Niagara Button; full notifications in pop-ups. Nested pop-ups unsupported by design.

## Niagara behaviour
- **Site:** swipe right on an app to open its pop-up. Create: long-press favorite → Edit Favorites → scroll → *Create pop-up folder*. Rename by long-pressing the folder → name.
- **Observed:** Productivity → *Folders & Pop-Ups* → sheet "Pop-ups are a more versatile version of folders … can contain apps, shortcuts, notifications, and even widgets" with *Create Pop-Up Folder*.

## Orbit today
Folders (home + list, many options), swipe-for-shortcuts (`ShortcutSwipe` right/left) showing app shortcuts, notification previews.

## Scope
1. Unify: a pop-up = anchored sheet opened by the existing shortcut swipe, containing (a) app shortcuts, (b) notifications (doc 07), (c) for folders: its apps, (d) optional widget(s).
2. Reuse `TouchAnchoredMenu`. Folder token format is persisted — add a new optional folder field, don't change existing encoding.
3. Widgets in pop-ups require widget-host id ownership per folder (see doc 15 + ARCHITECTURE widgets section).
Defer until 07 and 15.
