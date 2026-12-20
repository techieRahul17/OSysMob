# Phone checklist

Everything that still needs a check on a real phone or emulator. Each day adds its own section. Tick a box when the
result is right, and write down what happened when it is not.

**Phone:** _model and Android version_ · **Tested on:** _date_

## Before you start

1. Turn on **Developer options > USB debugging** on the phone and connect it.
2. Run `./gradlew :app:installDebug`.
3. Clear old crash logs with `adb logcat -b crash -c`.

## Day 1: home screen

- [ ] Open OSysMob from the current launcher: the setup card appears.
- [ ] Press Back: the app closes.
- [ ] Open it again and tap **Choose home app**: Android's home app setting opens.
- [ ] Choose OSysMob and press Home: OSysMob opens and the setup card is gone.
- [ ] Press Back on the home screen: nothing happens.
- [ ] Open another app, then press Home: OSysMob opens.
- [ ] Restart the phone: OSysMob opens after unlock.
- [ ] Turn on dark theme: the screen turns dark and stays readable.
- [ ] Set the largest font size: no text is cut off.
- [ ] Turn on TalkBack and swipe through the setup card: every text and the button are read aloud.

## Day 2: app drawer and search

- [ ] Tap **All apps**: the drawer slides up and shows every installed app with its icon, sorted by name.
- [ ] Open Chrome, press Home, then open Settings: both open, and Home returns to the home screen, not the drawer.
- [ ] Open the drawer and press Back: the home screen returns.
- [ ] Scroll quickly through the whole list: it stays smooth and every icon appears.
- [ ] Search for `set`: Settings is near the top. Press the keyboard's Go key: the first result opens.
- [ ] Search for `zzz`: a message says that no apps match. Tap the cross: all apps return.
- [ ] Open the drawer again after a search: the search field is empty.
- [ ] Install an app, then open the drawer: the new app is listed. Uninstall it: it disappears.
- [ ] Type a search and rotate the phone: the search text stays.
- [ ] Set the largest font size: app names are readable and nothing overlaps.
- [ ] Turn on TalkBack and swipe through the drawer: each app name is read once, as a button.
- [ ] If the phone has a work profile: work apps appear with a badge and open.

## Day 3: design tokens and dynamic color

- [ ] Android 12 or newer: change the wallpaper to one with a clearly different color, then press Home. The colors of
      the home screen and the drawer follow it.
- [ ] Android 11 or older: the home screen uses the built-in dark blue and off-white colors.
- [ ] Switch between light and dark theme while OSysMob is open: both screens change at once and stay readable.
- [ ] Compare the home screen and the drawer: background, text and button colors match.
- [ ] Tap **All apps** and the search field near their edges: both react on the first tap.

## After testing

- [ ] `adb logcat -d -b crash` shows no crash from `com.osysmob`.
