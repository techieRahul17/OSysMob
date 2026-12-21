# Architecture

OSysMob is one Android app made of small Gradle modules. Each feature has its own module so it can later move into a
custom Android system image.

## Modules

```text
app ──┬──> feature-home ─────┬──> core-design
      ├──> feature-drawer ───┤
      │                      └──> core-data
      ├──> feature-command ──────> core-design
      └──> feature-theme ─────> core-design and core-data
```

| Module | Owns |
| --- | --- |
| `app` | The single activity, switching between screens, the manifest entry that makes Android offer the app as a home screen, and the app icon |
| `feature-home` | The home pages, their cards, the dock, editing, and the check for the default home app |
| `feature-drawer` | The app drawer, search, and adding apps to the dock |
| `feature-command` | The command bar. For now it only says what is coming |
| `feature-theme` | The theme editor, and `SavedTheme`, which draws the whole app with the saved choices |
| `core-data` | The list of installed apps, opening them, the database with the home layout and the dock, and saved settings |
| `core-design` | Design tokens, the theme that every screen uses, and the shared swipe gesture |
| `build-logic` | Gradle convention plugins, so SDK levels, Compose and quality checks are configured once |

Three rules keep the modules independent:

1. Features never depend on other features.
2. Core modules never depend on features.
3. Only `app` knows about every feature.

## How a screen works

State flows down and events flow up:

```text
Android ──> DefaultHome ──> HomeViewModel ──> HomeRoute ──> HomeScreen
                                  ^                              │
                                  └────── refresh on resume      └──> opens the home app setting
```

`HomeLayoutRepository` feeds `HomeViewModel` in the same way. Edits go back through the view model to the database, and
the screen changes when the database reports the new layout.

- `HomeScreen` only draws the state it receives, so tests and previews need no device.
- `HomeRoute` connects that state to Android.
- `DefaultHome` hides the system call behind an interface, so tests can replace it.

## Saved data

`core-data` owns one Room database, `osysmob.db`, for lists such as pages, cards and dock slots, and one DataStore file,
`settings`, for single choices such as the theme. Features see only repositories, never the tables or keys.

- Every change is saved at once, so nothing is lost when Android stops the app.
- A new installation starts with one page and a clock. This runs only when the database is created, so a removed clock
  stays removed.
- Each database version is exported to `core-data/schemas`. When the tables change, raise the version, add a migration
  and test it against the exported file.

## Add a card

1. Add its name to `CardType`. Names are saved, so never rename or reuse one.
2. Draw it in `PageCards` inside `HomeCardSurface`.
3. Add its edit buttons in `PageCards` and `PageEditor`.

## Design tokens

Every color, text style, shape, distance and size lives in `DesignTokens`. Screens read them through `Tokens`:

```kotlin
Text(text, color = Tokens.color.mutedText, modifier = Modifier.padding(Tokens.spacing.m))
```

- Change a value in `DesignTokens.kt` and every screen follows. Material components follow too, because the Material
  theme is filled from the same tokens.
- `./gradlew detekt` fails when a feature module uses `MaterialTheme`, `Color`, `dp` or `sp` directly.
- Tests check that text has a contrast of at least 4.5 to 1, for the built-in and the wallpaper colors.

## Visual identity

- **Sea glass colors.** Cool, quiet teal-slate tones in light and dark. The accent marks only the main action on a
  screen, such as the all apps button.
- **One large element.** The clock: thin, tabular digits with hours and minutes on two lines. Everything else stays
  small and calm.
- **Built-in fonts.** The phone's own sans serif families, so the app needs no font downloads: thin for the clock,
  medium for headings and condensed for app names.
- **The thumb decides the layout.** The dock, the drawer search and the edit buttons sit at the bottom edge. Swipes work
  anywhere on the screen.

## Theme

The user's choices are saved as plain names in `core-data` (`ThemeSettings`). `feature-theme` turns them into a
`ThemeStyle` in `core-design`, which `OSysMobTheme` turns into tokens:

```text
ThemeSettings ──> toStyle() ──> ThemeStyle ──> OSysMobTheme ──> Tokens on every screen
 (saved names)                   (design values)
```

`SavedTheme` wraps the whole app, so a change in the editor restyles every screen as soon as it is saved. To add an
accent, add it to `Accents` and `AccentChoice`, map it in `toAccent()` and name it in the editor. The contrast test
checks it automatically.

## Gestures

`Modifier.verticalSwipe` in `core-design` reports a swipe up or down anywhere inside an element. A list inside
scrolls first; only what it cannot use counts. Every gesture also has a button or a TalkBack action.

| Where | Swipe up | Swipe down | Touch and hold |
| --- | --- | --- | --- |
| Home | All apps | Command bar | Edit the page; on a dock app, remove it |
| All apps | Scrolls | Home, when at the top | Add to or remove from the dock |
| Command bar | Home | Nothing | Nothing |

## Decisions

| Decision | Reason |
| --- | --- |
| Open the system setting instead of using the role request dialog | It works on every supported Android version. The dialog stops appearing after the user declines it twice. |
| Block Back only when OSysMob is the default home app | Nothing is behind a home screen, but someone who is only trying the app must be able to leave. |
| `singleTask` launch mode | Every press of Home returns to the same screen. |
| Turn app backup off | Later versions will hold calendar and notification data that should stay on the phone. |
| Use OSysMob's own colors by default | A recognizable look. Following the wallpaper becomes a choice in the theme editor. |
| Use Hilt for dependencies | Several features need the same app list, and tests can replace it. |
| Ask to see only apps with a launcher icon | It covers everything a drawer needs without the "query all packages" permission. |
| Read apps through `LauncherApps` | It is Android's service for home screens, and it includes work profile apps. |
| Keep the search text in the drawer screen | It survives rotation and disappears when the drawer closes. |
| Update the clock from Android's minute broadcast | Nothing runs between minutes, which saves battery, and changes to the time or time zone arrive the same way. |
| Pressing Home returns to the first page | It gives the user one fixed place to start from. |
| A dock slot the user never changed follows the default app | Choosing a new default phone or browser app in Android updates the dock too. |
| Edit by touching and holding, not with a button | The home screen stays calm; TalkBack offers "Edit home" as an action. |
| Keep single settings in DataStore and lists in Room | Each tool does what it is made for, and settings need no migrations. |
| Offer named choices instead of free sliders | Every combination stays readable and tested, and choices survive design updates. |
| Compile against SDK 36 | Every library in use supports it. Compose 1.13 and newer need SDK 37, so move both together. |

## Add a module

1. Create the folder with a `build.gradle.kts` that sets a `namespace` and applies `osysmob.android.library.compose`,
   or `osysmob.android.library` if the module has no UI. Add `osysmob.hilt` if it provides or needs dependencies.
2. Add it to `settings.gradle.kts`.
3. Add it to the table above.
