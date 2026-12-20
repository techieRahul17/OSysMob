# Roadmap

Each day has one deliverable and one test. Each week ends with a gate, and the next week starts only after it passes.

## Week 1: Foundations

**Gate:** OSysMob runs as the home screen of a spare phone all day without crashing.

Days 1 and 2 are built. Their checks on a real phone are still open in the
[phone checklist](PHONE_CHECKLIST.md).

| Day | Goal | Done when |
| --- | --- | --- |
| 1 | Become the home screen | Pressing Home offers and opens OSysMob |
| 2 | App grid and search | Chrome and Settings open from OSysMob |
| 3 | Design tokens | Changing one token restyles every screen |
| 4 | Home pages and clock card | The layout survives a restart |
| 5 | Dock and gestures | Gestures work one-handed on a real phone |
| 6 | Theme editor | Changes apply instantly and persist |
| 7 | Review and `v0.0.1` | CI passes and someone else can install the APK |

## Week 2: Modes and day

**Gate:** Deep Focus holds noisy notifications and lets VIP ones through. Meetings starts and ends by itself.

| Day | Goal | Done when |
| --- | --- | --- |
| 8 | Work Modes and manual switcher | Switching mode changes theme and wallpaper |
| 9 | Modes change the phone | Deep Focus hides social apps and silences chat |
| 10 | Day Rail | Today's events appear in order |
| 11 | "Now" marker and join button | The card updates as time passes |
| 12 | Automatic Meetings mode | The mode starts and ends with a calendar event |
| 13 | Notification digest | Noisy apps land in the digest and VIPs still ring |
| 14 | Review and `v0.1.0-alpha` | OSysMob has been the launcher for a full day |

## Week 3: AI and release

**Gate:** At least 90% of a 30-command test set is correct, and a stranger can install the APK from the README.

- Command bar with typed actions
- On-device AI for notification triage and task capture
- Demo video and `v0.1.0` release

## Later

- Move the shell into a custom Android build on a spare phone
- Cards that anyone can build, and shareable themes
