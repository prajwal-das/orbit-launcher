---
name: release
description: Prepare a Victoria Launcher release commit - bump versionCode/versionName in app/build.gradle.kts and write the fastlane changelog. Use when the user asks to cut, prepare or bump a release.
disable-model-invocation: true
---

# Release

A release is one commit titled `Release X.Y.Z` touching exactly two files:

1. `app/build.gradle.kts` — `versionCode` +1 and `versionName` (patch bump unless told otherwise;
   current scheme is 0.MINOR.PATCH, patch rolling past 9 e.g. 0.98.9 → 0.99.0).
2. `fastlane/metadata/android/en-US/changelogs/<new versionCode>.txt` — one `• ` bullet per
   user-visible change since the previous release, plain language, no issue numbers, thank
   contributors as `(thanks Name!)`. No trailing prose.

## Steps

1. Read the current version in `app/build.gradle.kts`, then `git log <last "Release" commit>..HEAD`
   and the previous few changelog files to match tone and length.
2. Draft the bullets from those commits (skip refactors/CI/docs with no user-visible effect). Show
   the draft and the new version numbers and get confirmation.
3. Run `./gradlew test lint`; stop if either fails.
4. Make the two edits and commit on a branch (never directly on `main` if it is protected).
5. Do **not** tag or push without being asked. Tagging `vX.Y.Z` triggers `release.yml`, which signs
   and publishes publicly with the changelog as notes — that is the outward-facing step.
