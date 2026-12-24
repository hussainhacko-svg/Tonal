package io.github.hussainhacko_svg.tonal.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.DateTimeException
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** https://open-meteo.com: free for non-commercial use, without a key. */
object OpenMeteo : WeatherProvider {
    private const val TIMEOUT_MILLIS = 10_000
    private const val MAX_RESULTS = 10

    override suspend fun forecast(place: Place, now: Long): Weather = parsing {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=${place.latitude}&longitude=${place.longitude}" +
            "&current=temperature_2m,weather_code,is_day&hourly=temperature_2m,weather_code,is_day" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&timeformat=unixtime&forecast_days=7"
        parseForecast(get(url), now)
    }

    override suspend fun search(query: String, language: String): List<FoundPlace> = parsing {
        val name = withContext(Dispatchers.IO) { URLEncoder.encode(query, "UTF-8") }
        parsePlaces(get("https://geocoding-api.open-meteo.com/v1/search?name=$name&count=$MAX_RESULTS&language=$language&format=json"))
    }

    private suspend fun <T> parsing(block: suspend () -> T): T = try {
        block()
    } catch (e: JSONException) {
        throw IOException(e)
    } catch (e: DateTimeException) {
        throw IOException(e)
    }

    private suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) throw IOException("HTTP ${connection.responseCode}")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    internal fun parseForecast(json: String, now: Long): Weather {
        val root = JSONObject(json)
        val current = root.getJSONObject("current")
        val hourly = root.getJSONObject("hourly")
        val daily = root.getJSONObject("daily")
        return Weather(
            fetchedAt = now,
            zone = zone(root),
            current = HourWeather(
                time = current.getLong("time") * 1000,
                temperature = current.getDouble("temperature_2m"),
                code = current.getInt("weather_code"),
                isDay = current.getInt("is_day") == 1,
            ),
            hours = hourly.rows("temperature_2m", "weather_code", "is_day") { time, (temperature, code, isDay) ->
                HourWeather(time, temperature, code.toInt(), isDay == 1.0)
            },
            days = daily.rows("temperature_2m_max", "temperature_2m_min", "weather_code") { time, (high, low, code) ->
                DayWeather(time, high, low, code.toInt())
            },
        )
    }

    /** Android may not know a new time zone, but the offset is right until the clocks change. */
    private fun zone(root: JSONObject): ZoneId = try {
        ZoneId.of(root.getString("timezone"))
    } catch (_: DateTimeException) {
        ZoneOffset.ofTotalSeconds(root.getInt("utc_offset_seconds"))
    }

    /** Joins the separate lists of a forecast. Times without a value are left out. */
    private fun <T> JSONObject.rows(vararg names: String, row: (Long, List<Double>) -> T): List<T> {
        val times = getJSONArray("time")
        val columns: List<JSONArray> = names.map(::getJSONArray)
        return (0 until times.length()).filter { i -> columns.none { it.isNull(i) } }
            .map { i -> row(times.getLong(i) * 1000, columns.map { it.getDouble(i) }) }
    }

    /** Without a match, the answer has no results at all. */
    internal fun parsePlaces(json: String): List<FoundPlace> {
        val results = JSONObject(json).optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).map { i ->
            val result = results.getJSONObject(i)
            val name = result.getString("name")
            FoundPlace(
                place = Place.at(name, result.getDouble("latitude"), result.getDouble("longitude")),
                region = listOf("admin1", "country").map { result.optString(it) }.filter { it.isNotEmpty() && it != name }
                    .distinct().joinToString(),
            )
        }.distinct()
    }
}
