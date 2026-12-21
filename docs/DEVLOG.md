# Devlog

Newest entry first.

## Day 6: theme editor (21 December 2026)

**Goal:** theme changes that apply instantly and persist.

**Built**

- A theme editor with five accents, three corner styles, three spacings and wallpaper colors
- `SavedTheme`, which draws the whole app with the saved choices and redraws it on every change
- Theme choices saved with DataStore
- A contrast test that checks every accent in light and dark

**Decided**

- Named choices instead of sliders, so every combination is tested to be readable.
- The editor opens from editing the home screen, next to Add page.

**Still to check:** Days 1 to 6 in [PHONE_CHECKLIST.md](PHONE_CHECKLIST.md).

**Next:** Day 7, review and the first release, `v0.0.1`.

## Day 5: dock and gestures, new look (21 December 2026)

**Goal:** gestures that work one-handed.

**Built**

- A dock with four apps and the all apps button, filled from Android's default phone, messages, browser and camera
- Swipe up for all apps and down for the command bar, anywhere on the screen
- Touch and hold to edit the home page or to change the dock
- A placeholder command bar module for week 3
- Database version 2 with a tested migration
- The sea glass theme: new colors, a large two-line clock and search at the bottom of the drawer

**Decided**

- OSysMob shows its own colors by default; following the wallpaper becomes an option on Day 6.
- Swipes count only what a scrolling list leaves over, so scrolling and swiping never fight.

**Still to check:** Days 1 to 5 in [PHONE_CHECKLIST.md](PHONE_CHECKLIST.md).

**Next:** Day 6, the theme editor.

## Day 4: home pages and clock card (21 December 2026)

**Goal:** a layout that survives an app restart.

**Built**

- Swipeable home pages with dots that show the position
- A clock card in the user's own time and date format
- **Edit home**, which adds and removes pages and clocks
- A Room database that saves every change at once

**Decided**

- Pressing Home returns to the first page. Closing the drawer returns to the page the user was on.
- The clock listens to Android's minute broadcast instead of running a timer.
- Moving cards and resizing them wait until there is more than one kind of card.

**Still to check:** Days 1 to 4 in [PHONE_CHECKLIST.md](PHONE_CHECKLIST.md).

**Next:** Day 5, the dock and gestures.

## Day 3: design tokens and dynamic color (21 December 2026)

**Goal:** changing one token restyles every screen.

**Built**

- Design tokens for color, type, shape, spacing and size, in light and dark
- Colors that follow the wallpaper on Android 12 and newer
- The home screen and the drawer use only tokens, and a detekt rule keeps it that way
- Contrast tests for the built-in and the wallpaper colors

**Decided**

- Wallpaper colors are on by default. Day 6 adds the theme editor with a choice.
- Material components get their theme from the tokens, so there is one source for every value.

**Still to check:** Days 1 to 3 in [PHONE_CHECKLIST.md](PHONE_CHECKLIST.md).

**Next:** Day 4, home pages, a clock card and a saved layout.

## Day 2: app drawer and search (20 December 2026)

**Goal:** open Chrome and Settings from OSysMob.

**Built**

- App drawer with every installed app, opened with the **All apps** button
- Search that ranks the best match first, understands initials, and opens the top result with the Go key
- `core-data` module that lists and opens apps, including apps in a work profile
- Hilt, because the app list is the first service that several features will share

**Decided**

- The drawer opens with a button for now. Day 5 adds the swipe gesture.
- The app asks Android to show only apps with a launcher icon, which avoids the sensitive "query all packages"
  permission.

**What broke, and the fix**

- The Day 1 formatting check covered only Gradle scripts, because the ktlint plugin did not support this Android build
  setup. Version 14.2.0 does, so all Kotlin files are checked now.
- A full parallel build ran out of memory while many other programs were open. [TESTING.md](TESTING.md) has a lighter
  command.

**Still to check:** Day 1 and Day 2 in [PHONE_CHECKLIST.md](PHONE_CHECKLIST.md).

**Next:** Day 3, design tokens and dynamic color.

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

**Still to check:** Day 1 in [PHONE_CHECKLIST.md](PHONE_CHECKLIST.md).

**Next:** Day 2, the app grid and search.
