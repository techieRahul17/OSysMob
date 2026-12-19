# Testing

## Automated checks

```sh
./gradlew verify
```

| Check | Run it alone | What it protects |
| --- | --- | --- |
| Tests | `./gradlew testDebugUnitTest` | Home registration, screen behavior, large text, no internet permission |
| Formatting | `./gradlew ktlintCheck` | Consistent style. Fix problems with `./gradlew ktlintFormat`. |
| Static analysis | `./gradlew detekt` | Common Kotlin mistakes |
| Android lint | `./gradlew :app:lintDebug` | Android, accessibility and security mistakes |

Tests run on the computer with Robolectric, so they need no phone or emulator. Reports are in each module's
`build/reports` folder.

### If Gradle says "Unable to establish loopback connection"

On some Windows PCs, Java cannot create its internal socket in the default temp folder. Point it to another folder, then
run Gradle again in the same PowerShell window:

```powershell
New-Item -ItemType Directory -Force C:\jtmp
$env:JAVA_TOOL_OPTIONS = "-Djdk.net.unixdomain.tmpdir=C:/jtmp"
```

## Manual check for Day 1

Install the app with `./gradlew :app:installDebug`, then check each row.

| Step | Expected result |
| --- | --- |
| Open OSysMob from the current launcher | The setup card appears |
| Press Back | The app closes |
| Open it again and tap **Choose home app** | Android's home app setting opens |
| Choose OSysMob and press Home | OSysMob opens and the setup card is gone |
| Press Back on the home screen | Nothing happens |
| Open another app, then press Home | OSysMob opens |
| Restart the phone | OSysMob opens after unlock |
| Turn on dark theme | The screen turns dark and stays readable |
| Set the largest font size | No text is cut off |
| Turn on TalkBack and swipe through the setup card | Every text and the button are read aloud |

Look for crashes after testing:

```sh
adb logcat -d -b crash
```

## Writing tests

- Test behavior the user would notice, not private details.
- Name a test after that behavior, for example `hides setup once this app is the home screen`.
- Test a bug before fixing it.
