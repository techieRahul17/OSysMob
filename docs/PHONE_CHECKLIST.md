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

## Day 4: home pages and clock card

- [ ] First start: the first page shows a card with the right time and date.
- [ ] Watch the clock until the minute changes: the card changes with the status bar clock.
- [ ] Switch between 12 and 24 hour time in Android's settings, then press Home: the card follows.
- [ ] Tap **Edit home**, then **Add page**: the new page slides in and two dots appear.
- [ ] Tap **Add clock** on the new page, then **Done**: the second page shows a clock.
- [ ] Swipe between the pages: it feels smooth and the dots follow.
- [ ] Go to the second page, open another app and press Home: the first page returns.
- [ ] Go to the second page, open **All apps** and press Back: the second page is still there.
- [ ] Restart the phone: both pages and their cards are still there.
- [ ] Remove the second page: the first page stays, and it offers no **Remove page** button.
- [ ] Set the largest font size: the time fits on one line.
- [ ] Turn on TalkBack: the time and date are read together, and the dots as "Page 1 of 2".

## Day 5: dock, gestures and new look

- [ ] The dock shows your phone, messages, browser and camera apps, and each opens with one tap.
- [ ] Touch and hold a dock app, choose **Remove from dock**: the space becomes empty and stays empty after a restart.
- [ ] Tap the empty space: all apps opens. Touch and hold an app, choose **Add to dock**: it fills the space.
- [ ] With four apps in the dock, adding a fifth says the dock is full.
- [ ] Holding the phone in one hand, swipe up with your thumb anywhere: all apps opens.
- [ ] In all apps, scroll down, then swipe down until the list is at the top: the home screen returns.
- [ ] Swipe down on the home screen: the command bar preview opens. Swipe up or press Back: it closes.
- [ ] Touch and hold an empty part of a page: editing starts. Back, **Done** and Home each end it.
- [ ] The clock shows hours and minutes on two lines and changes every minute.
- [ ] Check light mode, dark mode and the largest font size: everything is readable and nothing overlaps.
- [ ] The search field in all apps sits at the bottom and stays above the keyboard.
- [ ] With TalkBack, the home screen offers the actions **Edit home** and **Command bar**.
- [ ] Your previous layout from Day 4 is still there after updating the app.

## Day 6: theme editor

- [ ] Touch and hold a page, tap **Theme**: the theme editor opens.
- [ ] Tap each accent: the sample button, and after **Done** the home screen, change color at once.
- [ ] Try **Sharp**, **Soft** and **Round**: corners of the dock and buttons change at once.
- [ ] Try **Compact**, **Comfortable** and **Spacious**: the space between elements changes, buttons stay easy to tap.
- [ ] Restart the phone: your choices are still there.
- [ ] Turn on **Wallpaper colors** (Android 12 or newer): colors follow the wallpaper, and the accents are greyed out.
- [ ] Change the wallpaper with wallpaper colors on: OSysMob follows it.
- [ ] Tap **Reset**: the sea glass look returns.
- [ ] Check every accent in light and dark mode: all text is readable.
- [ ] At the largest font size, every option can still be reached by scrolling.

## After testing

- [ ] `adb logcat -d -b crash` shows no crash from `com.osysmob`.
