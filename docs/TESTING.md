# Testing

## Automated checks

```sh
./gradlew verify
```

| Check | Run it alone | What it protects |
| --- | --- | --- |
| Tests | `./gradlew testDebugUnitTest` | Home registration, saved layout, app search, screen behavior, large text, color contrast, no internet permission |
| Formatting | `./gradlew ktlintCheck` | Consistent style. Fix problems with `./gradlew ktlintFormat`. |
| Static analysis | `./gradlew detekt` | Common Kotlin mistakes |
| Android lint | `./gradlew :app:lintDebug` | Android, accessibility and security mistakes |

Tests run on the computer with Robolectric, so they need no phone or emulator. Reports are in each module's
`build/reports` folder.

### If the computer runs out of memory

Close programs you do not need, or run the checks one at a time:

```sh
./gradlew verify --no-parallel --max-workers=1
```

### If Gradle says "Unable to establish loopback connection"

On some Windows PCs, Java cannot create its internal socket in the default temp folder. Point it to another folder, then
run Gradle again in the same PowerShell window:

```powershell
New-Item -ItemType Directory -Force C:\jtmp
$env:JAVA_TOOL_OPTIONS = "-Djdk.net.unixdomain.tmpdir=C:/jtmp"
```

## Manual checks

[PHONE_CHECKLIST.md](PHONE_CHECKLIST.md) lists everything to check on a real phone, day by day. Add a section for each
new feature.

## Writing tests

- Test behavior the user would notice, not private details.
- Name a test after that behavior, for example `hides setup once this app is the home screen`.
- Test a bug before fixing it.
