package io.github.hussainhacko_svg.tonal.data

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneId

private const val HOUR_MILLIS = 60 * 60 * 1000L

/** A spot to show weather for, exact to about a kilometre. Without a [name] it is the user's own location. */
@ConsistentCopyVisibility
data class Place private constructor(val name: String?, val latitude: String, val longitude: String) {
    /** The same for every widget that shows this spot, so that they share its weather. */
    val key: String get() = "$latitude,$longitude"

    companion object {
        /** Rounds the coordinates, so that no exact position is stored or sent. */
        fun at(name: String?, latitude: Double, longitude: Double) = Place(name, round(latitude), round(longitude))

        /** Reads back stored coordinates, or returns null if they make no sense. */
        fun parse(name: String?, latitude: String?, longitude: String?): Place? {
            val lat = latitude?.toDoubleOrNull()?.takeIf { it in -90.0..90.0 } ?: return null
            val lon = longitude?.toDoubleOrNull()?.takeIf { it in -180.0..180.0 } ?: return null
            return at(name, lat, lon)
        }

        private fun round(degrees: Double) =
            BigDecimal(degrees).setScale(2, RoundingMode.HALF_UP).let { if (it.signum() == 0) "0.00" else it.toPlainString() }
    }
}

/** Temperatures are in Celsius and times in milliseconds since 1970. */
data class HourWeather(val time: Long, val temperature: Double, val code: Int, val isDay: Boolean)

data class DayWeather(val time: Long, val high: Double, val low: Double, val code: Int)

data class Weather(
    val fetchedAt: Long,
    val zone: ZoneId,
    val current: HourWeather,
    val hours: List<HourWeather>,
    val days: List<DayWeather>,
) {
    /** What to show as the present: the measurement while it is recent, then the forecast for this hour. */
    fun now(now: Long): HourWeather? =
        if (now - fetchedAt in 0 until HOUR_MILLIS) current else hours.lastOrNull { it.time <= now }?.takeIf { now - it.time < HOUR_MILLIS }

    /** The hours after the present one. */
    fun hoursAfter(now: Long): List<HourWeather> = hours.filter { it.time > now }

    /** Today, in the place's own time zone, and the days after it. */
    fun daysFrom(now: Long): List<DayWeather> {
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        return days.filter { !Instant.ofEpochMilli(it.time).atZone(zone).toLocalDate().isBefore(today) }
    }
}

/** What is known about the weather at one place, including how the last attempts to get it went. */
data class WeatherRecord(val weather: Weather? = null, val failures: Int = 0, val failedAt: Long = 0) {
    /** Whether the weather may be fetched now. [manual] is for when the user asks for it. */
    fun isDue(now: Long, manual: Boolean): Boolean {
        if (weather != null && now - weather.fetchedAt in 0 until MIN_AGE) return false
        if (failures == 0) return true
        val wait = if (manual) MANUAL_WAIT else (MIN_AGE shl (failures - 1).coerceAtMost(4)).coerceAtMost(MAX_WAIT)
        return now - failedAt !in 0 until wait
    }

    /** Whether to tell the user how old the weather is. */
    fun isOld(now: Long): Boolean = weather != null && (failures > 0 || now - weather.fetchedAt !in 0 until OLD_AGE)

    companion object {
        private const val MINUTE = 60_000L

        /** A place is never fetched more often than this. */
        const val MIN_AGE = 30 * MINUTE

        /** A little more than two regular updates. */
        const val OLD_AGE = 130 * MINUTE
        const val MAX_WAIT = 6 * 60 * MINUTE
        const val MANUAL_WAIT = MINUTE / 4
    }
}
