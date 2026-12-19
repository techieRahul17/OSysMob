# Devlog

Newest entry first.

## Day 1: become the home screen (20 December 2026)

**Goal:** pressing Home offers OSysMob and opens it.

**Built**

- Gradle project with `app`, `core-design` and `feature-home` modules and shared build rules
- Home-screen registration and a setup card that opens Android's home app setting
- Light and dark themes
- Tests, formatting, static analysis, lint and CI

**What broke, and the fix**

- Java could not open its loopback socket in the Windows temp folder. [TESTING.md](TESTING.md) has the workaround.
- Robolectric failed because the Windows user folder has spaces in its name. The build now keeps its jars in
  `.gradle/robolectric` inside the project.
- Lint showed that `allowBackup="false"` does not stop device transfers on Android 12 and newer, so explicit rules were
  added.

**Decided**

- The setup card opens the system setting instead of the role dialog, because the dialog stops appearing after two
  refusals.
- Hilt, Room and DataStore wait until a feature needs them.

**Still to check:** the manual checklist in [TESTING.md](TESTING.md) on an emulator or the spare phone.

**Next:** Day 2, the app grid and search.
