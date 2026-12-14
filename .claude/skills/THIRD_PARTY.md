# Third-party skills

jetpack-compose-performance, testing-setup, edge-to-edge, android-intent-security and
android-permissions-security are copied unmodified from https://github.com/android/skills
(commit be1f788, Google LLC, Apache-2.0 — see LICENSE-android-skills.txt).
To update, re-copy from that repo (or use the Android CLI: `android skills add`).

Deliberately not installed: r8-analyzer (needs protobuf and temporarily edits settings.gradle on
AGP < 9.3; this project is on 8.5.2) and android-profiler (ships a binary).
