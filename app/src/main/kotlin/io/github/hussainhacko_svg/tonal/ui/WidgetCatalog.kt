package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.StringRes
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.TonalWidget
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryLook
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidget
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarLook
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarOptions
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarReceiver
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarWidget
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClock
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockFace
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockHands
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockMarkers
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalLook
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidget
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherLook
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherPictures

enum class WidgetCategory(@param:StringRes val label: Int) {
    Time(R.string.category_time),
    Battery(R.string.battery_name),
    Weather(R.string.category_weather),
}

/** A complete look to start from. */
class WidgetPreset(@param:StringRes val name: Int, val options: WidgetOptions<*>)

/** The colors and fonts of the ready-made styles. Each widget combines them with looks of its own. */
private enum class ReadyStyle(@param:StringRes val label: Int, val style: WidgetStyle) {
    Clay(R.string.style_clay, WidgetStyle(WidgetColor(ColorFamily.Orange, 90))),
    DeepSea(R.string.style_deep_sea, WidgetStyle(WidgetColor(ColorFamily.Teal, 20))),
    Night(R.string.style_night, WidgetStyle(WidgetColor(ColorFamily.Gray, 10), font = WidgetFont.Condensed)),
    Moss(R.string.style_moss, WidgetStyle(WidgetColor(ColorFamily.Green, 90))),
    Rose(R.string.style_rose, WidgetStyle(WidgetColor(ColorFamily.Pink, 90), font = WidgetFont.Serif)),
    Lemon(R.string.style_lemon, WidgetStyle(WidgetColor(ColorFamily.Yellow, 90), font = WidgetFont.Heavy)),
    Paper(R.string.style_paper, WidgetStyle(WidgetColor(ColorFamily.Gray, 99), font = WidgetFont.Light)),
}

/** Every widget the app offers. The names are part of intents, so do not change them. */
enum class WidgetKind(
    val receiver: Class<out GlanceAppWidgetReceiver>,
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    val category: WidgetCategory,
    /** How many looks people can choose from, if there are several. */
    val looks: Int?,
) {
    DigitalClock(DigitalClockReceiver::class.java, R.string.digital_clock_name, R.string.digital_clock_description, WidgetCategory.Time, DigitalLook.entries.size),
    AnalogClock(AnalogClockReceiver::class.java, R.string.analog_clock_name, R.string.analog_clock_description, WidgetCategory.Time, ClockFace.entries.size),
    Battery(BatteryWidgetReceiver::class.java, R.string.battery_name, R.string.battery_description, WidgetCategory.Battery, BatteryLook.entries.size),
    CurrentWeather(CurrentWeatherReceiver::class.java, R.string.current_weather_name, R.string.current_weather_description, WidgetCategory.Weather, WeatherLook.entries.size),
    Date(DateWidgetReceiver::class.java, R.string.date_name, R.string.date_description, WidgetCategory.Time, null),
    Calendar(CalendarReceiver::class.java, R.string.calendar_name, R.string.calendar_description, WidgetCategory.Time, CalendarLook.entries.size),
    Forecast(ForecastReceiver::class.java, R.string.forecast_name, R.string.forecast_description, WidgetCategory.Weather, null),
    ;

    /** Placed over the whole width, and shown that way in the app. */
    val isWide: Boolean get() = this == Calendar || this == Forecast

    fun newWidget(): TonalWidget = when (this) {
        DigitalClock -> DigitalClock()
        AnalogClock -> AnalogClock()
        Battery -> BatteryWidget()
        CurrentWeather -> CurrentWeatherWidget()
        Date -> DateWidget()
        Calendar -> CalendarWidget()
        Forecast -> ForecastWidget()
    }

    /**
     * What the home screen of the app shows. [style] is the one that new widgets start with. The
     * others are wallpaper colors too, so that the widgets look like one set.
     */
    fun cover(style: WidgetStyle): WidgetOptions<*> = when (this) {
        DigitalClock -> DigitalClockOptions(style, look = DigitalLook.LargeHours)
        Battery -> BatteryWidgetOptions(WidgetStyle(WidgetColor(ColorFamily.WallpaperTertiary, 90)), BatteryLook.Fill, showStatus = false)
        CurrentWeather -> CurrentWeatherOptions(WidgetStyle(WidgetColor(ColorFamily.WallpaperPrimary, 30)), pictures = WeatherPictures.Color)
        Date -> DateWidgetOptions(WidgetStyle(WidgetColor(ColorFamily.WallpaperSecondary, 90)))
        Calendar -> CalendarOptions(style, CalendarLook.Split)
        else -> plain(style)
    }

    /** The first one is what a widget looks like when nobody chooses anything. */
    fun presets(style: WidgetStyle): List<WidgetPreset> =
        listOf(WidgetPreset(R.string.style_yours, plain(style))) + ReadyStyle.entries.map { WidgetPreset(it.label, ready(it)) }

    private fun plain(style: WidgetStyle): WidgetOptions<*> = when (this) {
        DigitalClock -> DigitalClockOptions(style)
        AnalogClock -> AnalogClockOptions(style)
        Battery -> BatteryWidgetOptions(style)
        CurrentWeather -> CurrentWeatherOptions(style)
        Date -> DateWidgetOptions(style)
        Calendar -> CalendarOptions(style)
        Forecast -> ForecastOptions(style)
    }

    private fun ready(ready: ReadyStyle): WidgetOptions<*> {
        val style = ready.style
        return when (this) {
            DigitalClock -> DigitalClockOptions(
                style,
                look = when (ready) {
                    ReadyStyle.Clay, ReadyStyle.Rose -> DigitalLook.LargeHours
                    ReadyStyle.DeepSea, ReadyStyle.Moss -> DigitalLook.Tiles
                    ReadyStyle.Night, ReadyStyle.Lemon -> DigitalLook.Stacked
                    ReadyStyle.Paper -> DigitalLook.Standard
                },
            )
            AnalogClock -> when (ready) {
                ReadyStyle.Clay -> AnalogClockOptions(style, ClockFace.Flower, ClockMarkers.None, hands = ClockHands.Bold)
                ReadyStyle.DeepSea -> AnalogClockOptions(style, ClockFace.Circle, ClockMarkers.Lines, hands = ClockHands.Slim)
                ReadyStyle.Night -> AnalogClockOptions(style, ClockFace.Sun, ClockMarkers.Minutes, hands = ClockHands.Classic)
                ReadyStyle.Moss -> AnalogClockOptions(style, ClockFace.Clover, ClockMarkers.Quarters)
                ReadyStyle.Rose -> AnalogClockOptions(style, ClockFace.Pill, ClockMarkers.None, hands = ClockHands.Bold)
                ReadyStyle.Lemon -> AnalogClockOptions(style, ClockFace.Square, ClockMarkers.Numbers)
                ReadyStyle.Paper -> AnalogClockOptions(style, ClockFace.None, ClockMarkers.Minutes, hands = ClockHands.Slim)
            }
            Battery -> BatteryWidgetOptions(
                style,
                when (ready) {
                    ReadyStyle.Clay, ReadyStyle.Rose -> BatteryLook.Fill
                    ReadyStyle.DeepSea, ReadyStyle.Paper -> BatteryLook.Wave
                    ReadyStyle.Night -> BatteryLook.Segments
                    ReadyStyle.Moss -> BatteryLook.Outline
                    ReadyStyle.Lemon -> BatteryLook.Number
                },
            )
            CurrentWeather -> CurrentWeatherOptions(
                style,
                pictures = if (ready in listOf(ReadyStyle.Rose, ReadyStyle.Lemon)) WeatherPictures.Plain else WeatherPictures.Color,
                look = when (ready) {
                    ReadyStyle.Clay, ReadyStyle.Moss -> WeatherLook.Picture
                    ReadyStyle.DeepSea, ReadyStyle.Paper -> WeatherLook.Card
                    ReadyStyle.Night, ReadyStyle.Rose -> WeatherLook.Temperature
                    ReadyStyle.Lemon -> WeatherLook.Standard
                },
            )
            Date -> DateWidgetOptions(style)
            Calendar -> CalendarOptions(
                style,
                when (ready) {
                    ReadyStyle.Clay, ReadyStyle.Rose -> CalendarLook.Split
                    ReadyStyle.DeepSea, ReadyStyle.Moss -> CalendarLook.Tiles
                    ReadyStyle.Night -> CalendarLook.Dots
                    ReadyStyle.Lemon -> CalendarLook.Week
                    ReadyStyle.Paper -> CalendarLook.Month
                },
            )
            Forecast -> ForecastOptions(
                style,
                pictures = if (ready in listOf(ReadyStyle.Rose, ReadyStyle.Lemon)) WeatherPictures.Plain else WeatherPictures.Color,
            )
        }
    }
}
