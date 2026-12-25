package io.github.hussainhacko_svg.tonal

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryLook
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarLook
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockFace
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockHands
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockMarkers
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalLook
import io.github.hussainhacko_svg.tonal.widgets.orStyle
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastContent
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.TemperatureUnit
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherLook
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherPictures
import org.junit.Assert.assertEquals
import org.junit.Test

/** Widgets placed with 0.1.0-beta.1 must look the same after an update. These are the keys it wrote. */
class StoredOptionsTest {
    private fun stored(vararg options: Pair<String, Any>): Preferences = mutablePreferencesOf().also {
        WidgetStyle().writeTo(it)
        for ((key, value) in options) {
            if (value is Boolean) it[booleanPreferencesKey(key)] = value else it[stringPreferencesKey(key)] = value as String
        }
    }

    @Test
    fun digitalClock() = assertEquals(
        DigitalClockOptions(WidgetStyle(), showDate = false, look = DigitalLook.Standard),
        DigitalClockOptions.from(stored("show_date" to false)),
    )

    @Test
    fun analogClock() = assertEquals(
        AnalogClockOptions(WidgetStyle(), ClockFace.Flower, ClockMarkers.Numbers, showSeconds = true, hands = ClockHands.Standard),
        AnalogClockOptions.from(stored("face" to "Flower", "markers" to "Numbers", "show_seconds" to true)),
    )

    @Test
    fun battery() = assertEquals(
        BatteryWidgetOptions(WidgetStyle(), BatteryLook.Bar, showStatus = false),
        BatteryWidgetOptions.from(stored("battery_look" to "Bar", "show_status" to false)),
    )

    @Test
    fun weather() {
        assertEquals(
            CurrentWeatherOptions(unit = TemperatureUnit.Celsius, pictures = WeatherPictures.Plain, look = WeatherLook.Standard),
            CurrentWeatherOptions.from(stored("temperature_unit" to "Celsius")),
        )
        assertEquals(
            ForecastOptions(pictures = WeatherPictures.Plain, content = ForecastContent.Days),
            ForecastOptions.from(stored("forecast_content" to "Days")),
        )
    }

    /** The launcher can report a widget added from the app while the widget stores its first style. */
    @Test
    fun theDefaultStyleDoesNotReplaceChosenOptions() {
        val chosen = CalendarOptions(WidgetStyle(WidgetColor(ColorFamily.Orange, 90)), CalendarLook.Split).toPreferences()
        assertEquals(chosen, chosen.orStyle(WidgetStyle()))
        assertEquals(CalendarOptions(), CalendarOptions.from(mutablePreferencesOf().orStyle(WidgetStyle())))
    }
}
