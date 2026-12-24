# Tonal: agent guide

Tonal is a free, open source Android app that gives people a small set of polished Material 3 home screen widgets.

**Your role:** work as an expert Android app developer. Recommend the best option and explain trade-offs in plain language, raise platform limits early, check current official Android docs instead of relying on memory, and finish things properly rather than quickly.

[RULES.md](RULES.md) holds the requirements for every change. If the two files conflict, RULES.md wins.

## Status

The project is public at https://github.com/hussainhacko-svg/Tonal. Keep this section current.

All six version 1 widgets, the gallery and the settings were built by 2026-12-24. On the Android 12 emulator (Arabic) and the Android 17 emulator (English), in Pixel Launcher, a minified release build passed: adding, configuring, two copies with different options, reboot, app update, removal, offline weather, city search and approximate location. Taps open the right apps, and the app's own language can be switched on Android 17. Resizing the new widgets by hand was tried only for the battery widget on Android 12; the device tests cover the other sizes. After the reboot, Android 12 showed every widget correctly by itself. On Android 17 the overloaded emulator's launcher stopped responding, so there the widgets were only checked after opening the app.

The first beta is `0.1.0-beta.1` (version code 1), published as a GitHub pre-release. Every new release needs a higher version code and the same signing key.

Next steps:

1. Settle the owner's decisions in [RELEASING.md](RELEASING.md).
2. Test on a real phone and in launchers other than Pixel Launcher, and have the Arabic reviewed.
3. Add store screenshots, then release.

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

| Widget | Shows | Target sizes (columns x rows) |
|---|---|---|
| Digital clock | Time, with the date when space allows | 2x1, 2x2, 4x2 |
| Analog clock | Clock face in a choice of shapes | 2x2, 4x4 |
| Date | Weekday, day, month | 1x1, 2x1, 2x2 |
| Battery | Level and charging state | 1x1, 2x1, 2x2 |
| Current weather | Temperature, condition, place | 2x1, 2x2 |
| Forecast | Coming hours and days | 4x2, 4x4 |

The app itself has a widget gallery, a configuration screen with live preview for each widget, and settings. Each widget adds a few choices of its own to the shared style.

### Shared style

- **Background:** color and grade, opacity down to 0%, a gradient with a second color, and whether light backgrounds darken in dark mode.
- **Text:** font, size, position, and main and secondary color. Only grades that are readable on the background are offered.
- **Shape:** corners, and a border with its own color.

The code is in `design` (`WidgetStyle`, `WidgetColor`, `WidgetSurface`, `setStyledClock`) and `ui/StyleOptions.kt`. A new widget draws inside `WidgetSurface`, uses `SizeMode.Exact`, loads its options with `loadWidgetState`, and shows `StyleOptions` and `StyleActions` on its configuration screen. Text that is not a clock needs its own `styled_text` layout for each font.

**Not in version 1:** world clock, countdown, notes, to-do, photo, calendar, music, Bluetooth battery.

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

## Open questions

Settle these before the first public release. [RELEASING.md](RELEASING.md) has the findings and a recommendation for each.

- **Name:** "Tonal" is also a fitness brand, and nobody has checked whether it is free to use. The app ID contains it.
- **Signing:** GitHub and F-Droid builds need the same key, or users cannot update from one to the other.
- **Developer verification:** not needed for GitHub or F-Droid yet, but Google plans to extend it worldwide from 2027.
- **Testers:** which real phones and launchers are available, and who will review the Arabic.
