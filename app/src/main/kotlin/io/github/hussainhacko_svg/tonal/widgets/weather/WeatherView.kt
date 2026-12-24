package io.github.hussainhacko_svg.tonal.widgets.weather

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import io.github.hussainhacko_svg.tonal.data.DayWeather
import io.github.hussainhacko_svg.tonal.data.HourWeather
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.Weather
import io.github.hussainhacko_svg.tonal.data.WeatherRecord
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** What a weather widget has to show. */
internal sealed interface WeatherView {
    /** The user has not chosen a place yet. */
    data object NoPlace : WeatherView

    data object Loading : WeatherView

    /** There is no weather that still applies, and the last attempt to get it did not work. */
    data object Unavailable : WeatherView

    data class Ready(
        val weather: Weather,
        val current: HourWeather,
        val now: Long,
        /** Whether to tell how old the weather is. */
        val isOld: Boolean,
        val isUpdating: Boolean,
    ) : WeatherView
}

internal fun weatherView(place: Place?, record: WeatherRecord?, isUpdating: Boolean, now: Long): WeatherView {
    if (place == null) return WeatherView.NoPlace
    val weather = record?.weather
    val current = weather?.now(now)
    return when {
        weather != null && current != null -> WeatherView.Ready(weather, current, now, record.isOld(now), isUpdating)
        isUpdating || record == null || record.failures == 0 -> WeatherView.Loading
        else -> WeatherView.Unavailable
    }
}

/** The time that weather widgets show. Observable, so that widgets being drawn move on with it. */
internal object WeatherClock {
    var now: Long by mutableLongStateOf(System.currentTimeMillis())
        private set

    fun refresh() {
        now = System.currentTimeMillis()
    }
}

/** Made-up weather for previews of widgets that have no place yet. */
internal fun sampleWeather(now: Long): Weather {
    val zone = ZoneId.systemDefault()
    val hour = Instant.ofEpochMilli(now).atZone(zone).truncatedTo(ChronoUnit.HOURS)
    val codes = listOf(2, 0, 0, 1, 3, 61, 80, 2)
    val current = HourWeather(now, 23.0, 2, isDay = true)
    return Weather(
        fetchedAt = now,
        zone = zone,
        current = current,
        hours = (0L..23L).map {
            HourWeather(hour.plusHours(it).toInstant().toEpochMilli(), 23.0 - it % 8, codes[(it % 8).toInt()], isDay = it < 6)
        },
        days = (0L..6L).map {
            val start = hour.toLocalDate().plusDays(it).atStartOfDay(zone).toInstant().toEpochMilli()
            DayWeather(start, 25.0 - it, 16.0 - it, codes[(it + 1).toInt()])
        },
    )
}
