# Tonal

Free, open source Material 3 home screen widgets for Android 12 and later, in English and Arabic.

| Widget | Shows |
|---|---|
| Digital clock | Time, with the date when there is space |
| Analog clock | A clock face in a choice of shapes |
| Date | Weekday, day and month |
| Calendar | The month with today marked, or this week |
| Battery | Level and charging state |
| Current weather | Temperature, conditions and place |
| Forecast | The coming hours and days |

The clocks, calendar, battery and current weather come in several looks and in sizes from 1x1 to full width. Each widget has its own style: color, opacity, gradient, font, text size, position, corners and border.

Tonal has no ads, tracking or accounts. It uses the internet only for weather and city search. Your approximate location is optional and never read in the background.

A beta is available under [Releases](https://github.com/hussainhacko-svg/Tonal/releases). It was tested only on emulators, not yet on a real phone. See [RELEASING.md](RELEASING.md) for what is left before the first stable release.

## Personalization in the 0.4.0 development build

Open **Widgets → My widgets** to see each copy on your home screen. Tap a preview to edit that copy. To reuse its appearance, tap **Copy style**, edit another widget, then choose **Paste style** and **Save**. You can also paste when adding a widget. The clock face, weather location and other widget-specific settings stay with the destination.

Use **Save as new style** in the editor to keep a named copy. Under **My style → Saved styles**, tap a name to edit, rename, duplicate or delete it. **Use for new widgets** copies that style to your default. Later edits to the saved style leave your default and placed widgets alone. Styles and the last copied appearance stay inside Tonal.

## Build

Needs the Android SDK and JDK 17 or later.

```sh
./gradlew assembleDebug
```

## License

Tonal is licensed under the [GNU General Public License v3.0](LICENSE). Its icons, clock faces and weather pictures were drawn for it and have the same license.

It uses AndroidX and Jetpack Compose libraries and the Kotlin standard library (all Apache License 2.0).

Weather data by [Open-Meteo.com](https://open-meteo.com/), under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). City search is based on [GeoNames](https://www.geonames.org/), also CC BY. Open-Meteo's free service is for non-commercial use only.
