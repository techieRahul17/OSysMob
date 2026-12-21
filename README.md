# OSysMob

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

An open-source Android home screen for working professionals. The goal is a phone that reshapes itself around your
day, understands plain language, and keeps that intelligence on the device.

OSysMob is a normal Android app that takes over the Home button. It needs no root and no flashing, and every app you
already use keeps working.

> **Status: early development.** Today OSysMob can become your home screen, list your apps and open them. It has not been
> tested for daily use yet, so try it on an emulator or a spare phone.

## Features

| Feature | What it does | Status |
| --- | --- | --- |
| Home screen | Opens when you press Home and guides you through setup | Available |
| Home pages and clock card | Swipeable pages that you can edit, with a saved layout | Available |
| App drawer and search | Finds and opens any installed app | Available |
| Dock and gestures | Four apps within thumb reach; swipe up for all apps, down for the command bar | Available |
| Sea glass theme | Calm light and dark colors with a large, thin clock | Available |
| Theme editor | Five accents, three corner styles, three spacings and wallpaper colors, live and saved | Available |
| Work Modes | Deep Focus, Meetings, Commute and Off-duty change the whole phone | Next |
| Day Rail | Shows today's calendar as a timeline with a "now" marker | Planned |
| Notification digest | Holds noise and lets important people through | Planned |
| Command bar | Turns plain language into actions, on the device. Opens today with a preview | Planned |

The [roadmap](docs/ROADMAP.md) lists the order and the test each step must pass.

## Build and install

You need:

- JDK 21 or newer
- The Android SDK with platform 36, with `ANDROID_HOME` pointing to it
- An emulator or phone with Android 8.0 or newer. On a phone, turn on **Developer options > USB debugging**.

Clone the repository, open a terminal in its folder, and run:

```sh
./gradlew :app:installDebug
```

On Windows PowerShell, use `.\gradlew` instead of `./gradlew`.

Open **OSysMob**, tap **Choose home app**, and select OSysMob. Press Home to check that it opens.

### Go back to your old home screen

Open **Settings > Apps > Default apps > Home app** and choose your previous launcher. If you cannot reach Settings, run:

```sh
adb shell am start -a android.settings.HOME_SETTINGS
```

Uninstalling also restores the previous launcher: `adb uninstall com.osysmob`.

## Test

```sh
./gradlew verify
```

This one command runs the formatting check, static analysis, Android lint, all tests, and the debug build. CI runs the
same command on every push. See [testing](docs/TESTING.md) for details and the
[phone checklist](docs/PHONE_CHECKLIST.md) for the manual checks.

## Project structure

```text
app/             Entry point, home-screen registration and navigation
core-data/       Installed apps, the dock and the saved home layout
core-design/     Design tokens and theme shared by every screen
feature-command/ Command bar (a preview for now)
feature-drawer/  App drawer, search and dock options
feature-home/    Home pages, clock, dock, gestures and setup
feature-theme/   Theme editor and the saved theme
build-logic/     Gradle rules shared by every module
config/          Static analysis rules
docs/            Vision, architecture, roadmap, testing, privacy and devlog
```

The [architecture guide](docs/ARCHITECTURE.md) explains how the modules fit together.

## Privacy

OSysMob does not request internet access, so Android prevents it from sending anything. A test fails if that
permission is ever added. Read the [privacy statement](docs/PRIVACY.md).

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) to get started. Report security problems privately, as described in
[SECURITY.md](SECURITY.md).

## License

Code and artwork are licensed under the [Apache License 2.0](LICENSE).

Android is a trademark of Google LLC. OSysMob is not affiliated with or endorsed by Google.
