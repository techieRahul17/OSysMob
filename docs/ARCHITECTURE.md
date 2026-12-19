# Architecture

OSysMob is one Android app made of small Gradle modules. Each feature has its own module so it can later move into a
custom Android system image.

## Modules

```text
app ──> feature-home ──> core-design
 └───────────────────────────^
```

| Module | Owns |
| --- | --- |
| `app` | The single activity, the manifest entry that makes Android offer the app as a home screen, and the app icon |
| `feature-home` | The home screen, its state, and the check for the default home app |
| `core-design` | Colors and the theme that every screen uses |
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

- `HomeScreen` only draws the state it receives, so tests and previews need no device.
- `HomeRoute` connects that state to Android.
- `DefaultHome` hides the system call behind an interface, so tests can replace it.

## Decisions

| Decision | Reason |
| --- | --- |
| Open the system setting instead of using the role request dialog | It works on every supported Android version. The dialog stops appearing after the user declines it twice. |
| Block Back only when OSysMob is the default home app | Nothing is behind a home screen, but someone who is only trying the app must be able to leave. |
| `singleTask` launch mode | Every press of Home returns to the same screen. |
| Turn app backup off | Later versions will hold calendar and notification data that should stay on the phone. |
| Add Hilt, Room and DataStore when a feature needs them | Unused libraries slow the build and hide what the app does. |
| Compile against SDK 36 | Every library in use supports it. Compose 1.13 and newer need SDK 37, so move both together. |

## Add a module

1. Create the folder with a `build.gradle.kts` that applies `osysmob.android.library` and sets a `namespace`.
2. Add it to `settings.gradle.kts`.
3. Add it to the table above.
