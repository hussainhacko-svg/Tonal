# Tonal: agent guide

Tonal is a free, open source Android app that gives people a small set of polished Material 3 home screen widgets.

**Your role:** work as an expert Android app developer. Recommend the best option and explain trade-offs in plain language, raise platform limits early, check current official Android docs instead of relying on memory, and finish things properly rather than quickly.

[RULES.md](RULES.md) holds the requirements for every change. If the two files conflict, RULES.md wins.

## Status

The project is public at https://github.com/hussainhacko-svg/Tonal. Keep this section current.

The first six widgets, the gallery and the settings were built by 2026-12-24. On the Android 12 emulator (Arabic) and the Android 17 emulator (English), in Pixel Launcher, a minified release build passed: adding, configuring, two copies with different options, reboot, app update, removal, offline weather, city search and approximate location. Taps open the right apps, and the app's own language can be switched on Android 17. Resizing the new widgets by hand was tried only for the battery widget on Android 12; the device tests cover the other sizes. After the reboot, Android 12 showed every widget correctly by itself. On Android 17 the overloaded emulator's launcher stopped responding, so there the widgets were only checked after opening the app.

The betas are published as GitHub pre-releases: `0.1.0-beta.1` (version code 1), `0.1.0-beta.2` (version code 2), `0.2.0-beta.1` (version code 3), `0.3.0-beta.1` (version code 4) and `0.4.0-beta.1` (version code 5). Every new release needs a higher version code and the same signing key.

New in the second beta (2026-12-25): sizes from 1x1 to full width, and several looks for the clocks, battery and current weather. The device tests passed on both emulators. A minified release build was tried in Pixel Launcher: updating over the beta, adding, choosing looks and restarting on both; resizing to 1x1 and full width and removing on both; two copies with different looks on Android 17. The setup screens were seen in dark mode and at 200% font size. The owner then chose icon B and the app design from the mockups, and both were built the same day: a home screen with a featured widget and categories, a page for each widget with eight ready-made styles, and new setup screens. All 66 device tests passed on both emulators. The minified release build was tried in Pixel Launcher on both: updating over the beta, adding a widget with a ready-made style, and restarting. The new screens were seen in light on both, dark in Arabic on Android 12, at 200% font size in English on Android 17, and in landscape. The themed (one-color) icon was seen in light and dark on Android 17.

New in `0.2.0-beta.1` (2026-12-25): a calendar widget with five looks, much faster pictures and previews in the app, quicker saving, a design pass over the app's screens, and a fix for colors that could get lost when adding a ready-made style (`0.1.0-beta.2` has that bug). All 75 device tests passed on both emulators. The minified release build was tried in Pixel Launcher on both: updating over `0.1.0-beta.2`; adding, changing, resizing (1x1 to full width) and removing a calendar; a new day; and current weather from "Choose a place" to live data. Tried on one only: restarting with a calendar and tapping it (Android 12); two calendars with different styles, setting the clock back, and a live forecast (Android 17). Home, the calendar page, the weather setup and Settings were seen at 200% font size in Arabic on Android 12; the calendar's own setup screen was not.

New in `0.3.0-beta.1` (2026-12-25): the owner chose the "C Mosaic" mockup, and it was built the same day. The app now has a bar with three screens: Widgets (every widget on one page, laid out like a home screen), My style (the style for new widgets) and Settings. A setup screen starts with an overview of tiles; an open tile turns the others into a row under the preview, which stays in view. Previews also keep up while a slider moves, and show a large widget at its true size. All 80 device tests passed on both emulators. A minified release build was tried in Pixel Launcher on both: adding a clock in a ready-made style, then changing its corners. The new screens were seen in light on both, dark in English on Android 17, and at 200% font size and in landscape in Arabic on Android 12. The signed release was then tried on both: updating over `0.2.0-beta.1` with a calendar placed, adding all seven widgets, restarting, choosing a city for current weather, and opening the setup screens of the date, calendar and forecast widgets. Not tried with this release: resizing and removing by hand, and a live forecast.

The [27 December audit](docs/audit-2026-12-27.md) covers local fixes since the last beta. Unit tests and lint passed, and the debug and minified builds succeeded. Device tests ran on Android 12 and 17 emulators. In Pixel Launcher, a minified build signed for testing kept two different clock styles on Android 12. On Android 17, city search, a live Cairo forecast, resizing and removal worked. These checks cover the local build only. Real phone and other launcher checks remain open.

New in `0.4.0-beta.1` (built 2026-12-27, published 2026-12-28): the release adds My widgets, named saved styles and copying styles between widgets. The keyboard’s Done key saves a style when the keyboard covers the buttons in landscape.

All 90 device tests passed on both emulators before the keyboard change. After it, all 10 tests for the app screens, style library and widget editor passed again on each. A clean app build passed all 48 unit tests and lint. In Pixel Launcher, the minified test APK kept two different clock layouts on Android 12 (English, light) and a battery widget on Android 17 (Arabic, dark). On Android 17 at 200% font size in landscape, Done rejected a duplicate name and saved a new one. Deleting that style left the original and the battery widget intact. The signed release was then tried in Pixel Launcher on both: updating over `0.3.0-beta.1` with a calendar placed, opening its editor from My widgets, saving a style, and restarting. All 90 device tests passed on Android 17 (English). On Android 12 (Arabic) 89 passed; the other expected Latin digits, and passed after the test was corrected. That correction came after the release tag and does not affect the app.

Next steps:

1. Settle the owner's decisions in [RELEASING.md](RELEASING.md).
2. Test on a real phone and in launchers other than Pixel Launcher, and have the Arabic reviewed.
3. Add store screenshots, then release.

See [ROADMAP.md](ROADMAP.md) for future versions, priorities and feature ideas. The version numbers are tentative. Confirm scope changes with the owner under [RULES.md](RULES.md) before implementation.

## Owner's decisions

Do not change these without asking.

| Topic | Decision |
|---|---|
| Audience | Public, free |
| Minimum Android | 12 (API 31) |
| Style | Material 3 |
| App ID | `io.github.hussainhacko_svg.tonal` |
| License | GPL-3.0 |
| Release | Open source, through GitHub and F-Droid |
| Languages | English and Arabic |
| Weather location | City search, plus optional approximate location |
| Styling | Every widget that can be styled shares the same style options (see below) |
| Colors | A curated palette with many grades per color, not a free color picker |
| New widgets | Each widget keeps its own style; one saved style is the default for new ones |
| TalkBack | Not a feature: no special spoken text, no TalkBack checks |

## Version 1

| Widget | Shows | Sizes (columns x rows) |
|---|---|---|
| Digital clock | Time, with the date when space allows | 1x1 to full width |
| Analog clock | Clock face in a choice of shapes | 1x1 to full width |
| Date | Weekday, day, month | 1x1 to full width |
| Calendar | The month with today marked, or this week; no events | 1x1 to full width |
| Battery | Level and charging state | 1x1 to full width |
| Current weather | Temperature, condition, place | 1x1 to full width |
| Forecast | Coming hours and days | 2x2 to full width |

The app itself (`ui/TonalApp.kt`) has a widget gallery, the style for new widgets and settings, plus a page for each widget with ready-made styles and a setup screen with a live preview. The options on a setup screen are grouped in panels (`ui/Panel.kt`): color, text and shape for every widget, plus `ownPanels` for its own choices. Leaving with unsaved changes asks first.

**My widgets** in the gallery reads each provider’s current IDs from Android on resume. A tap opens the existing configuration activity for that ID. **Saved styles** in My style manages named copies. `design/StyleLibrary.kt` stores only `WidgetStyle` values and names in a separate local DataStore, including the last copied style. Apply styles with `withStyle` to preserve all other options. New widgets, the default and saved styles all use independent snapshots.

### Looks

Besides the shared style, the clocks, calendar, battery and current weather have several looks, chosen from small pictures (`ui/LookOption.kt`). A new look follows the whole shared style, falls back to a simpler one where it does not fit, and never changes what already placed widgets show. Text position has no effect where there is no free space to move in: digital tiles, one-cell weather, and the first and last items of a row.

### Ready-made styles

`ui/WidgetCatalog.kt` lists every widget with its presets. "Yours" is the saved default style; the others combine shared colors and fonts with looks of that widget. The app sends the chosen options along when it asks the launcher to add the widget, and `WidgetAddedReceiver` stores them once the launcher says it was placed. If a launcher never says so, the widget keeps the default style.

### Shared style

- **Background:** color and grade, opacity down to 0%, a gradient with a second color, and whether light backgrounds darken in dark mode.
- **Text:** font, size, position, and main and secondary color. Only grades that are readable on the background are offered.
- **Shape:** corners, and a border with its own color.

The code is in `design` (`WidgetStyle`, `WidgetColor`, `WidgetSurface`, `setStyledClock`) and `ui/StyleOptions.kt`. A new widget extends `TonalWidget` and draws inside `WidgetSurface`. Its setup screen extends `WidgetConfigActivity`, and it needs an entry in `WidgetKind`. Text that is not a clock needs its own `styled_text` layout for each font.

**Not in version 1:** world clock, countdown, notes, to-do, photo, calendar events, music, Bluetooth battery.

## Technical defaults

Chosen by the agent, not the owner. They can change for a good reason; tell the owner when they do.

- **UI:** Kotlin, Jetpack Compose with Material 3 for the app, Glance for widgets.
- **Structure:** start with one `:app` module, with packages for `widgets`, `design`, `data` and `ui`. Split it only when there is a real need.
- **Storage:** DataStore. Widget options use Glance's own per-widget state, which is deleted with the widget. Cached weather gets its own store.
- **Background work:** WorkManager.
- **Weather:** Open-Meteo for forecasts and city search. No API key.
- **SDK:** target 37, compile against 37.2, which the current Compose libraries need (37.1 or later).
- **Kotlin:** the version built into the Android Gradle Plugin. Keep the Compose compiler plugin on the same version, and do not apply the `kotlin-android` plugin.
- **Data flow:** source → repository → local storage → widget.

## Platform facts to design around

- Widgets are drawn by the launcher from RemoteViews. Glance supports much less than Compose, so check that it can do something before designing around it.
- `TextClock` and `AnalogClock` update themselves without waking the app. Glance has no equivalent, so embed them with `AndroidRemoteViews`. `TextClock` can also show the date.
- Launchers ignore fonts bundled with an app, because they draw widgets in a restricted context. Only Android's own font families work, and manufacturers may change how those look. Preview and test widgets with `asLauncher()`, which has the same restrictions.
- Tinting a shape that has no fill fills it, so outline drawables need a transparent fill.
- Glance skips content whose inputs have not changed. Anything else a widget depends on, such as the system language, must be observable; see `SystemLocale`.
- Glance's `actionStartActivity` adds a data URI, so implicit intents match no app. Use a `PendingIntent` on a RemoteViews view.
- Glance alone brings in an old WorkManager that crashes minified builds, so keep the direct dependency. Always run a release build before calling something done.
- WorkManager adds four install-time permissions, none of which prompt the user: wake lock, network state, start at boot and foreground service.
- Periodic work runs at most every 15 minutes, and often later. The battery level will lag.
- A manifest receiver does not get `ACTION_POWER_CONNECTED` or `ACTION_POWER_DISCONNECTED` (tested on Android 12 and 17). Instead, work that requires charging updates the battery widget. Android starts it once it considers the phone to be charging, which can take a while after plugging in. Nothing similar exists for unplugging, which shows at the next 15-minute update.
- Glance draws at most five times a second, so its `compose` takes about 0.2 seconds however simple the widget is, and many at once can hang. The app draws its pictures with `TonalWidget.picture`, which takes a few milliseconds. It draws once, so nothing in it may wait for changes, such as `collectAsState` on a store.
- `update` on a widget needs background work to start first, unless it is already running. Setup screens keep it running with `keepReady`: on the Android 12 emulator, a widget is redrawn about 0.06 seconds after Save instead of 0.33.
- A preview must finish the drawing it started before it takes the newest options. Starting over on every change shows nothing new while a slider moves, on a phone that draws slower than the finger. `WidgetPreviewTest` checks this.
- Widgets choose their layout by size, so preview them at their real size and shrink the finished picture with `scale`.
- Nothing moves a date mark by itself. `NewDayAlarm` redraws calendars after midnight with an inexact alarm that does not wake the phone. `TIME_SET` and `TIMEZONE_CHANGED` reach manifest receivers.
- Launchers put an update into the views they already have. Call `removeAllViews` before `addView`, or everything shows twice; `ReadyStylesTest` checks this.
- Launchers cannot inflate `Space` in a RemoteViews layout. Use an empty `FrameLayout`.
- Launchers save and restore the state of widget views. A `ProgressBar` needs `saveEnabled="false"`, or an old level replaces the current one.
- `AnalogClock` shrinks its drawings to fit but never enlarges them, so the clock drawings are large.
- Glance composes with the application context, so the app's own words follow the app's language, not the launcher's. See `AppLocale`.
- Glance stores the class names of placed widgets, so `proguard-rules.pro` keeps them the same between releases.
- Launchers differ in grid size, padding and corner radius, so a cell has no fixed dp size.
- F-Droid accepts only open source dependencies, so location comes from the platform `LocationManager`.

## Commands

This Mac uses the Java bundled with Android Studio:

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew assembleDebug testDebugUnitTest lintDebug # build, unit tests, lint
./gradlew connectedDebugAndroidTest                 # tests on every running emulator
```

Emulators: `Tonal_API_31` (Android 12) and `Medium_Phone_API_37.0` (Android 17). Start one with `~/Library/Android/sdk/emulator/emulator -avd <name>`.

On the Windows test machine, use Android Studio’s bundled JDK and the local Android SDK in PowerShell.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:ANDROID_HOME = "$HOME\AppData\Local\Android\Sdk"
.\gradlew.bat :app:clean :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest :app:assembleRelease --no-build-cache
```

The local test emulators `TonalBeta31` and `TonalBeta37` live under `build/avd`. Set `ANDROID_AVD_HOME` to that directory to use them. Cleaning just `:app` preserves the emulator disks, screenshots and test APK in the root `build` directory.

## Open questions

Settle these before the first public release. [RELEASING.md](RELEASING.md) has the findings and a recommendation for each.

- **Name:** "Tonal" is also a fitness brand, and nobody has checked whether it is free to use. The app ID contains it.
- **Signing:** GitHub and F-Droid builds need the same key, or users cannot update from one to the other.
- **Developer verification:** not needed for GitHub or F-Droid yet, but Google plans to extend it worldwide from 2027.
- **Testers:** which real phones and launchers are available, and who will review the Arabic.
