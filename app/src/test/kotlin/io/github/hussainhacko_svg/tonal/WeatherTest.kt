package io.github.hussainhacko_svg.tonal

import androidx.datastore.preferences.core.emptyPreferences
import io.github.hussainhacko_svg.tonal.data.DayWeather
import io.github.hussainhacko_svg.tonal.data.HourWeather
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.Weather
import io.github.hussainhacko_svg.tonal.data.WeatherRecord
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastContent
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.TemperatureUnit
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherView
import io.github.hussainhacko_svg.tonal.widgets.weather.followIfAutomatic
import io.github.hussainhacko_svg.tonal.widgets.weather.weatherView
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE

class WeatherTest {
    private val tokyo = ZoneId.of("Asia/Tokyo")
    private val midnight = ZonedDateTime.of(2026, 12, 24, 0, 0, 0, 0, tokyo).toInstant().toEpochMilli()
    private val noon = midnight + 12 * HOUR
    private val cairo = Place.at("Cairo", 30.06263, 31.24967)

    private val weather = Weather(
        fetchedAt = noon,
        zone = tokyo,
        current = HourWeather(noon, 99.0, 0, true),
        hours = (0L..47L).map { HourWeather(midnight + it * HOUR, it.toDouble(), 0, true) },
        days = (0L..6L).map { DayWeather(midnight + it * 24 * HOUR, 0.0, 0.0, 0) },
    )

    @Test
    fun placesAreRoundedAndShared() {
        assertEquals("30.06,31.25", cairo.key)
        assertEquals(cairo.key, Place.at(null, 30.0601, 31.2501).key)
        assertEquals("0.00,-0.13", Place.at("London", -0.001, -0.1278).key)
    }

    @Test
    fun damagedPlacesAreIgnored() {
        assertEquals(cairo, Place.parse("Cairo", "30.06", "31.25"))
        assertNull(Place.parse("Cairo", null, "31.25"))
        assertNull(Place.parse("Cairo", "NaN", "31.25"))
        assertNull(Place.parse("Cairo", "91", "31.25"))
    }

    @Test
    fun lateLocationOnlyChangesWidgetsStillUsingAutomaticLocation() {
        val updated = Place.at(null, 31.0, 32.0)
        val named = CurrentWeatherOptions(place = cairo).toPreferences()
        assertEquals(named, named.followIfAutomatic(updated))
        assertEquals(emptyPreferences(), emptyPreferences().followIfAutomatic(updated))

        val forecast = ForecastOptions(place = Place.at(null, 1.0, 2.0), unit = TemperatureUnit.Fahrenheit)
        assertEquals(forecast.copy(place = updated), ForecastOptions.from(forecast.toPreferences().followIfAutomatic(updated)))
    }

    @Test
    fun freshWeatherIsNeverFetchedAgain() {
        val record = WeatherRecord(weather)
        assertFalse(record.isDue(noon + 29 * MINUTE, manual = false))
        assertFalse(record.isDue(noon + 29 * MINUTE, manual = true))
        assertTrue(record.isDue(noon + 30 * MINUTE, manual = false))
        assertTrue("clock was set back", record.isDue(noon - HOUR, manual = false))
    }

    @Test
    fun waitsLongerAfterEveryError() {
        fun wait(failures: Int) = (1..1000).first { WeatherRecord(null, failures, noon).isDue(noon + it * MINUTE, manual = false) }
        assertEquals(listOf(30, 60, 120, 240, 360, 360), (1..6).map(::wait))
        assertEquals(360, wait(100))
        assertTrue(WeatherRecord(null, 6, noon).isDue(noon + MINUTE, manual = true))
        assertTrue(WeatherRecord().isDue(noon, manual = false))
    }

    @Test
    fun failedRefreshShowsTheAgeEvenBeforeTheFirstHour() {
        val now = noon + WeatherRecord.MIN_AGE
        val record = WeatherRecord(weather, failures = 1, failedAt = now)
        val view = weatherView(cairo, record, isUpdating = false, now) as WeatherView.Ready
        assertEquals(weather.current, view.current)
        assertTrue(view.isOld)
        assertFalse(WeatherRecord(weather).isOld(now))
    }

    @Test
    fun oldWeatherMovesOnToTheForecast() {
        assertEquals(99.0, weather.now(noon + 59 * MINUTE)!!.temperature, 0.0)
        assertEquals(15.0, weather.now(noon + 3 * HOUR + MINUTE)!!.temperature, 0.0)
        assertNull(weather.now(midnight + 48 * HOUR))
        assertEquals(13.0, weather.hoursAfter(noon).first().temperature, 0.0)
    }

    @Test
    fun daysStartInThePlacesOwnTimeZone() {
        assertEquals(midnight, weather.daysFrom(midnight + MINUTE).first().time)
        assertEquals(midnight + 24 * HOUR, weather.daysFrom(midnight + 24 * HOUR).first().time)
    }

    @Test
    fun everySituationHasAView() {
        fun view(place: Place?, record: WeatherRecord?, updating: Boolean = false, now: Long = noon) =
            weatherView(place, record, updating, now)
        assertEquals(WeatherView.NoPlace, view(null, null))
        assertEquals(WeatherView.Loading, view(cairo, null))
        assertEquals(WeatherView.Unavailable, view(cairo, WeatherRecord(null, 1, noon)))
        assertEquals(WeatherView.Loading, view(cairo, WeatherRecord(null, 1, noon), updating = true))
        assertFalse((view(cairo, WeatherRecord(weather)) as WeatherView.Ready).isOld)
        assertTrue((view(cairo, WeatherRecord(weather, 2, noon), now = noon + 3 * HOUR) as WeatherView.Ready).isOld)
        assertEquals(WeatherView.Unavailable, view(cairo, WeatherRecord(weather, 5, noon), now = noon + 100 * HOUR))
    }

    @Test
    fun convertsAndRoundsTemperatures() {
        assertEquals("22°", TemperatureUnit.Celsius.format(21.6, Locale.ENGLISH))
        assertEquals("0°", TemperatureUnit.Celsius.format(-0.4, Locale.ENGLISH))
        assertEquals("-40°", TemperatureUnit.Fahrenheit.format(-40.0, Locale.ENGLISH))
        assertEquals("212°", TemperatureUnit.Fahrenheit.format(100.0, Locale.ENGLISH))
    }

    @Test
    fun optionsSurviveStorage() {
        for (place in listOf(cairo, Place.at(null, 1.0, 2.0), null)) {
            val current = CurrentWeatherOptions(place = place, unit = TemperatureUnit.Fahrenheit)
            assertEquals(current, CurrentWeatherOptions.from(current.toPreferences()))
            val forecast = ForecastOptions(place = place, content = ForecastContent.Days)
            assertEquals(forecast, ForecastOptions.from(forecast.toPreferences()))
        }
        assertEquals(CurrentWeatherOptions(), CurrentWeatherOptions.from(emptyPreferences()))
        assertEquals(ForecastOptions(), ForecastOptions.from(emptyPreferences()))
    }
}
