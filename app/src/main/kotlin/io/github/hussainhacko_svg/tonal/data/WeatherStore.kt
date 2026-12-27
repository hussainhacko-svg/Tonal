package io.github.hussainhacko_svg.tonal.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.DateTimeException
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private val Context.weatherStore by preferencesDataStore("weather", ReplaceFileCorruptionHandler { emptyPreferences() })

/** The last weather of every place that a widget shows. */
class WeatherStore(private val context: Context) {
    /** Null if nothing was ever tried for this place. */
    fun record(place: Place): Flow<WeatherRecord?> =
        context.weatherStore.data.map { it[stringPreferencesKey(place.key)] }
            .distinctUntilChanged()
            .map { it?.let(::decode) }
            .flowOn(Dispatchers.Default)

    /** Everything stored, by [Place.key]. */
    fun records(): Flow<Map<String, WeatherRecord>> = context.weatherStore.data.map { stored ->
        stored.asMap().mapNotNull { (key, value) -> decode(value as String)?.let { key.name to it } }.toMap()
    }

    suspend fun save(place: Place, record: WeatherRecord) {
        context.weatherStore.edit { it[stringPreferencesKey(place.key)] = encode(record) }
    }

    /** Forgets every place except [places]. */
    suspend fun keepOnly(places: Collection<Place>) {
        val keys = places.map { it.key }.toSet()
        context.weatherStore.edit { stored -> stored.asMap().keys.filter { it.name !in keys }.forEach { stored.remove(it) } }
    }
}

internal fun encode(record: WeatherRecord): String = JSONObject().apply {
    put("failures", record.failures)
    put("failedAt", record.failedAt)
    record.weather?.let { weather ->
        put("fetchedAt", weather.fetchedAt)
        put("zone", weather.zone.id)
        put("current", encode(weather.current))
        put("hours", JSONArray(weather.hours.map(::encode)))
        put("days", JSONArray(weather.days.map { JSONArray(listOf(it.time, it.high, it.low, it.code)) }))
    }
}.toString()

private fun encode(hour: HourWeather) = JSONArray(listOf(hour.time, hour.temperature, hour.code, hour.isDay))

/** Null if the text comes from a version that stored something else. */
internal fun decode(text: String): WeatherRecord? = try {
    val json = JSONObject(text)
    val weather = if (!json.has("current")) null else Weather(
        fetchedAt = json.getLong("fetchedAt"),
        zone = ZoneId.of(json.getString("zone")),
        current = hour(json.getJSONArray("current")),
        hours = json.getJSONArray("hours").arrays().map(::hour),
        days = json.getJSONArray("days").arrays().map { DayWeather(it.getLong(0), it.getDouble(1), it.getDouble(2), it.getInt(3)) },
    )
    WeatherRecord(weather, json.getInt("failures"), json.getLong("failedAt"))
} catch (_: JSONException) {
    null
} catch (_: DateTimeException) {
    null
}

private fun hour(array: JSONArray) = HourWeather(array.getLong(0), array.getDouble(1), array.getInt(2), array.getBoolean(3))

private fun JSONArray.arrays(): List<JSONArray> = (0 until length()).map(::getJSONArray)
