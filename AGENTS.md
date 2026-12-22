# Tonal: agent guide

Tonal is a free, open source Android app that gives people a small set of polished Material 3 home screen widgets.

**Your role:** work as an expert Android app developer. Recommend the best option and explain trade-offs in plain language, raise platform limits early, check current official Android docs instead of relying on memory, and finish things properly rather than quickly.

[RULES.md](RULES.md) holds the requirements for every change. If the two files conflict, RULES.md wins.

## Status

The project is public at https://github.com/hussainhacko-svg/Tonal. The digital clock was built 2026-12-22 and works on the Android 12 and 17 emulators. Still to check for it: TalkBack, and a real phone. Keep this section current.

Next steps:

1. Build the date, analog clock, battery, current weather and forecast widgets, in that order, following the digital clock's pattern.
2. Finish the gallery and settings, then prepare the release.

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

## Version 1

| Widget | Shows | Target sizes (columns x rows) |
|---|---|---|
| Digital clock | Time, with the date when space allows | 2x1, 2x2, 4x2 |
| Analog clock | Clock face in a choice of shapes | 2x2, 4x4 |
| Date | Weekday, day, month | 1x1, 2x1, 2x2 |
| Battery | Level and charging state | 1x1, 2x1, 2x2 |
| Current weather | Temperature, condition, place | 2x1, 2x2 |
| Forecast | Coming hours and days | 4x2, 4x4 |

The app itself has a widget gallery, a configuration screen with live preview for each widget, and settings. Widget options are color (wallpaper or built-in palette), light/dark/system, background opacity, and a few choices specific to that widget.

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
- Glance skips content whose inputs have not changed. Anything else a widget depends on, such as the system language, must be observable; see `SystemLocale`.
- Glance's `actionStartActivity` adds a data URI, so implicit intents match no app. Use a `PendingIntent` on a RemoteViews view.
- Glance alone brings in an old WorkManager that crashes minified builds, so keep the direct dependency. Always run a release build before calling something done.
- WorkManager adds four install-time permissions, none of which prompt the user: wake lock, network state, start at boot and foreground service.
- Periodic work runs at most every 15 minutes, and often later. The battery level will lag.
- Android's docs disagree on whether a manifest receiver gets `ACTION_POWER_CONNECTED` and `ACTION_POWER_DISCONNECTED`: the battery guide says to use one, but the list of exempt broadcasts omits them. Test on a device before relying on it.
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

Settle these before the first public release:

- **Name:** "Tonal" is also a fitness brand, and nobody has checked whether it is free to use. The app ID contains it.
- **Signing:** if GitHub and F-Droid builds are signed with different keys, users cannot update from one to the other. Reproducible builds may solve this.
- **Developer verification:** check what Google requires for apps installed from outside Google Play.
- **Testers:** which real phones and launchers are available, and who will review the Arabic.
