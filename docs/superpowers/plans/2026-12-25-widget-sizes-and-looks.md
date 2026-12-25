# Widget sizes and looks: implementation plan

> **For agentic workers:** use superpowers:executing-plans, task by task.

**Goal:** Every clock, battery and weather widget fits more sizes and has several clearly different looks.

**Architecture:** Each widget keeps its options class and gains an enum option whose default is today's look. Layout is chosen from the space inside `WidgetSurface`. Shapes Android cannot draw as a progress bar are white bitmaps made by the app and tinted like the other drawings.

**Tech stack:** Kotlin, Glance, RemoteViews, Compose Material 3. No new dependencies.

**Spec:** `docs/superpowers/specs/2026-12-25-sizes-looks-identity-design.md`

**Not in this plan:** the icon and app design. They get their own plan once the owner approves the mockups.

## Global constraints

- Do not commit. RULES.md: only when the owner asks.
- Options stored by 0.1.0-beta.1 must read as today's looks. No renamed constants, keys or widget classes.
- Text contrast at least 4.5:1, icons 3:1. Colors only from `WidgetStyle` and `WidgetColor`.
- Every new string in English and Arabic. Clocks are never mirrored.
- Nothing clipped at 40x40, 57x102, 127x51, 130x220 or 269x117 dp, or at 200% font size.
- Finish one widget before the next.

## Review focus

1. A widget placed with the beta, after updating: same look (Task 1).
2. Battery at 0%, 1% and 100%: the drawing is empty, visible and complete (Task 2).
3. Arabic split-tile clock: hours stay left of minutes (Task 4).
4. Old weather at 1x1: its time is shown (Task 5).
5. Color weather pictures on a gradient, in dark mode: at least 3:1 (Task 5).

## Tasks

### Task 1: Shared groundwork

**Files:** create `ui/LookOption.kt`, `androidTest/.../Sizes.kt`, `test/.../StoredOptionsTest.kt`; modify `ui/WidgetConfigActivity.kt`.

**Produces:**
- `@Composable fun <T> LookOption(@StringRes title: Int, choices: List<T>, selected: T, label: (T) -> Int, drawing: (T) -> Int, onSelect: (T) -> Unit)`: a row of static pictures with names, each at least 48x48 dp.
- `val SMALL_SIZES: List<DpSize>`: the five sizes above.
- `val EXTREME_STYLES: List<WidgetStyle>`: every font, smallest text, full corners. `problemsInEveryStyle` gets `styles: List<WidgetStyle> = TEST_STYLES`.
- Preview size choice on the setup screen: this widget, small, wide, large.

- [x] `StoredOptionsTest`: preferences holding only the beta's keys read as options equal to today's defaults, for all five options classes. Extended by each later task.
- [x] Build the picker and the preview sizes. Unit tests and lint pass.

### Task 2: Battery

**Files:** create `widgets/battery/BatteryDrawing.kt`, `res/layout/battery_picture.xml`, look drawings; modify `BatteryWidget.kt`, `BatteryWidgetOptions.kt`, `BatteryWidgetConfigActivity.kt`, strings, `BatteryWidgetTest`, `ContactSheets`.

**Produces:** `BatteryLook` gains `Fill`, `Segments`, `Outline`, `Wave`. `fun batteryLevelMask(look: BatteryLook, percent: Int, widthPx: Int, heightPx: Int): Bitmap` and `batteryTrackMask(...)` with the same parameters.

- [x] Try the wavy ring first, on Android 12, through `asLauncher()`. If it cannot be drawn well, drop `Wave` and record it.
- [x] Test: for each new look the level mask is empty at 0%, not empty at 1%, and covers more at 100% than at 50%.
- [x] Test: each new look fits at `SMALL_SIZES` in `EXTREME_STYLES`, while charging, in both languages.
- [x] Implement, then look at the contact sheets.

### Task 3: Analog clock

**Files:** new hand, face and dial drawings; modify `AnalogClock.kt`, `AnalogClockOptions.kt`, its config activity, `analog_clock_info.xml`, strings, tests.

**Produces:** `enum class ClockHands { Standard, Slim, Bold, Classic }`, key `"hands"`, default `Standard`. `ClockFace` gains `Pill` and `Sun`; `ClockMarkers` gains `Quarters` and `Minutes`.

- [x] Test: a missing `"hands"` key reads as `Standard`; every combination draws at 40x40 and 150x150.
- [x] Set `minResizeWidth` and `minResizeHeight` to 40dp. Implement, then look at the contact sheets.

### Task 4: Digital clock

**Files:** create `res/layout/digital_clock_tiles.xml`, `digital_clock_hours.xml`; modify `DigitalClock.kt`, `DigitalClockOptions.kt`, `ClockPatterns.kt`, its config activity, `digital_clock_info.xml`, strings, tests.

**Produces:** `enum class DigitalLook { Standard, Stacked, LargeHours, Tiles }`, key `"digital_look"`, default `Standard`. `fun hourOnly(pattern: String): String`.

- [x] Test: `hourOnly("h:mm a") == "h"`, `hourOnly("HH:mm") == "HH"`.
- [x] Test: with an Arabic context the hour tile's left edge is left of the minute tile's.
- [x] Test: each look fits at `SMALL_SIZES` in `EXTREME_STYLES`, with the widest times in both languages.
- [x] Set `minResizeWidth` to 40dp. Implement, then look at the contact sheets.

### Task 5: Weather

**Files:** create `widgets/weather/WeatherColors.kt`, `WeatherLooks.kt`, color picture layers; modify `CurrentWeatherWidget.kt`, `ForecastWidget.kt`, `WeatherOptions.kt`, `WeatherWidget.kt`, `WeatherConfigActivity.kt`, both info files, strings, tests.

**Produces:** `enum class WeatherLook { Standard, Temperature, Picture, Card }`, key `"weather_look"`. `enum class WeatherPictures { Plain, Color }`, key `"weather_pictures"`, default `Plain`. `fun WidgetStyle.pictureColor(family: ColorFamily): WidgetColor`.

- [x] Unit test: `pictureColor` has at least 3:1 contrast on the background and second color, in light and dark, for every family and background grade.
- [x] Test at 40x40 first: no place, loading, unavailable and old weather each show something, and old weather shows its time.
- [x] Test: each look fits at `SMALL_SIZES` in `EXTREME_STYLES`; the forecast at 110x110, 130x220 and 269x117.
- [x] Set the smallest sizes to 40x40 and 110x110. Implement, then look at the contact sheets.

### Task 6: Try it for real

- [x] `./gradlew assembleDebug testDebugUnitTest lintDebug` and `connectedDebugAndroidTest` pass on Android 12 and 17.
- [x] Release build: update over the beta, add, reconfigure and reboot on both; see the status in AGENTS.md for what was tried on only one.
- [x] Update the size table and status in AGENTS.md, and the store texts. Picker previews stay the same, because the default looks did not change.
