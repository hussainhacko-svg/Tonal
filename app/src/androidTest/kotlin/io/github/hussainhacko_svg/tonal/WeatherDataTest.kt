package io.github.hussainhacko_svg.tonal

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.data.FoundPlace
import io.github.hussainhacko_svg.tonal.data.OpenMeteo
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.Weather
import io.github.hussainhacko_svg.tonal.data.WeatherProvider
import io.github.hussainhacko_svg.tonal.data.WeatherRecord
import io.github.hussainhacko_svg.tonal.data.WeatherRepository
import io.github.hussainhacko_svg.tonal.data.WeatherStore
import io.github.hussainhacko_svg.tonal.data.decode
import io.github.hussainhacko_svg.tonal.data.encode
import io.github.hussainhacko_svg.tonal.widgets.weather.sampleWeather
import java.io.IOException
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherDataTest {
    @Test
    fun readsAForecast() {
        val weather = OpenMeteo.parseForecast(forecast("Africa/Cairo"), 5)
        assertEquals(5, weather.fetchedAt)
        assertEquals(ZoneId.of("Africa/Cairo"), weather.zone)
        assertEquals(1798071300_000, weather.current.time)
        assertEquals(-1.5, weather.current.temperature, 0.0)
        assertEquals(false, weather.current.isDay)
        assertEquals("a row with a gap is left out", listOf(13.9, 12.0), weather.hours.map { it.temperature })
        assertEquals(20.5, weather.days.single().high, 0.0)
        assertEquals(61, weather.days.single().code)
    }

    @Test
    fun unknownTimeZonesFallBackToTheOffset() {
        assertEquals(ZoneOffset.ofHours(2), OpenMeteo.parseForecast(forecast("Mars/Olympus"), 5).zone)
    }

    @Test
    fun readsPlaces() {
        val json = """{"results":[{"name":"Paris","latitude":48.85341,"longitude":2.3488,"country":"France","admin1":"Ile"},
            {"name":"Singapore","latitude":1.28967,"longitude":103.85007,"country":"Singapore"}]}"""
        val places = OpenMeteo.parsePlaces(json)
        assertEquals(FoundPlace(Place.at("Paris", 48.85, 2.35), "Ile, France"), places[0])
        assertEquals("", places[1].region)
        assertEquals(emptyList<FoundPlace>(), OpenMeteo.parsePlaces("""{"generationtime_ms":0.1}"""))
    }

    @Test
    fun recordsSurviveStorage() {
        val record = WeatherRecord(sampleWeather(1798071300_000), failures = 2, failedAt = 9)
        assertEquals(record, decode(encode(record)))
        assertEquals(WeatherRecord(null, 1, 7), decode(encode(WeatherRecord(null, 1, 7))))
        assertNull(decode("something else"))
    }

    @Test
    fun widgetsForOnePlaceShareARequest() = runBlocking {
        val provider = FakeProvider()
        val repository = WeatherRepository(context, provider) { NOW }
        List(5) { async { repository.refresh(PLACE) } }.awaitAll()
        assertEquals(1, provider.requests)
        assertFalse(WeatherRepository.isUpdating(PLACE))
        forget()
    }

    @Test
    fun anErrorKeepsTheLastWeather() = runBlocking {
        var now = NOW
        val provider = FakeProvider()
        val repository = WeatherRepository(context, provider) { now }
        repository.refresh(PLACE)
        provider.isBroken = true
        now += WeatherRecord.MIN_AGE
        repository.refresh(PLACE)
        val record = WeatherStore(context).record(PLACE).first()!!
        assertNotNull(record.weather)
        assertEquals(1, record.failures)
        now += WeatherRecord.MANUAL_WAIT
        repository.refresh(PLACE)
        assertEquals("waits after an error", 2, provider.requests)
        provider.isBroken = false
        repository.refresh(PLACE, manual = true)
        assertEquals(WeatherRecord(sampleWeather(now)), WeatherStore(context).record(PLACE).first())
        forget()
    }

    @Test
    fun forgetsPlacesNoWidgetShows() = runBlocking {
        val store = WeatherStore(context)
        store.save(PLACE, WeatherRecord())
        store.keepOnly(emptyList())
        assertNull(store.record(PLACE).first())
    }

    private suspend fun forget() = WeatherStore(context).keepOnly(emptyList())

    private class FakeProvider : WeatherProvider {
        var requests = 0
        var isBroken = false

        override suspend fun forecast(place: Place, now: Long): Weather {
            assertTrue(WeatherRepository.isUpdating(place))
            assertTrue(WeatherRepository.isUpdating(Place.at(null, 1.0, 2.0)))
            assertFalse(WeatherRepository.isUpdating(Place.at("Other", 3.0, 4.0)))
            requests++
            if (isBroken) throw IOException("broken")
            return sampleWeather(now)
        }

        override suspend fun search(query: String, language: String) = emptyList<FoundPlace>()
    }

    private companion object {
        const val NOW = 1798071300_000
        val PLACE = Place.at("Test", 1.0, 2.0)

        fun forecast(zone: String) = """{"utc_offset_seconds":7200,"timezone":"$zone",
            "current":{"time":1798071300,"interval":900,"temperature_2m":-1.5,"weather_code":3,"is_day":0},
            "hourly":{"time":[1798063200,1798066800,1798070400],"temperature_2m":[13.9,null,12],"weather_code":[3,3,0],"is_day":[0,0,1]},
            "daily":{"time":[1798063200],"weather_code":[61],"temperature_2m_max":[20.5],"temperature_2m_min":[11.1]}}"""
    }
}
