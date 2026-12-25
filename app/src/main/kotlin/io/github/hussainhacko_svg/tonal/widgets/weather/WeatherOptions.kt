package io.github.hussainhacko_svg.tonal.widgets.weather

import androidx.annotation.StringRes
import androidx.core.text.util.LocalePreferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.enum
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

enum class TemperatureUnit(@param:StringRes val label: Int) {
    Automatic(R.string.unit_automatic),
    Celsius(R.string.unit_celsius),
    Fahrenheit(R.string.unit_fahrenheit),
    ;

    /** [celsius] in this unit, in the way of writing numbers of [locale]. */
    fun format(celsius: Double, locale: Locale): String {
        val isFahrenheit = when (this) {
            Automatic -> LocalePreferences.getTemperatureUnit(locale) == LocalePreferences.TemperatureUnit.FAHRENHEIT
            else -> this == Fahrenheit
        }
        val degrees = if (isFahrenheit) celsius * 9 / 5 + 32 else celsius
        return NumberFormat.getIntegerInstance(locale).format(degrees.roundToInt()) + "°"
    }
}

/** What every weather widget lets people choose. */
interface WeatherOptions<T : WeatherOptions<T>> : WidgetOptions<T> {
    val place: Place?
    val unit: TemperatureUnit
    val pictures: WeatherPictures

    fun withPlace(place: Place): T

    fun withUnit(unit: TemperatureUnit): T

    fun withPictures(pictures: WeatherPictures): T
}

private val PLACE_NAME = stringPreferencesKey("place_name")
private val PLACE_LATITUDE = stringPreferencesKey("place_latitude")
private val PLACE_LONGITUDE = stringPreferencesKey("place_longitude")
private val UNIT = stringPreferencesKey("temperature_unit")
private val PICTURES = stringPreferencesKey("weather_pictures")

internal fun readPlace(preferences: Preferences): Place? =
    Place.parse(preferences[PLACE_NAME], preferences[PLACE_LATITUDE], preferences[PLACE_LONGITUDE])

internal fun Place.writeTo(preferences: MutablePreferences) {
    if (name == null) preferences.remove(PLACE_NAME) else preferences[PLACE_NAME] = name
    preferences[PLACE_LATITUDE] = latitude
    preferences[PLACE_LONGITUDE] = longitude
}

private fun WeatherOptions<*>.toSharedPreferences(): MutablePreferences = mutablePreferencesOf().also {
    style.writeTo(it)
    place?.writeTo(it)
    it[UNIT] = unit.name
    it[PICTURES] = pictures.name
}

data class CurrentWeatherOptions(
    override val style: WidgetStyle = WidgetStyle(),
    override val place: Place? = null,
    override val unit: TemperatureUnit = TemperatureUnit.Automatic,
    override val pictures: WeatherPictures = WeatherPictures.Plain,
    val look: WeatherLook = WeatherLook.Standard,
) : WeatherOptions<CurrentWeatherOptions> {
    override fun withStyle(style: WidgetStyle) = copy(style = style)

    override fun withPlace(place: Place) = copy(place = place)

    override fun withUnit(unit: TemperatureUnit) = copy(unit = unit)

    override fun withPictures(pictures: WeatherPictures) = copy(pictures = pictures)

    override fun toPreferences(): Preferences = toSharedPreferences().also { it[LOOK] = look.name }

    companion object {
        private val LOOK = stringPreferencesKey("weather_look")

        fun from(preferences: Preferences) = CurrentWeatherOptions(
            style = WidgetStyle.from(preferences),
            place = readPlace(preferences),
            unit = preferences.enum(UNIT, TemperatureUnit.Automatic),
            pictures = preferences.enum(PICTURES, WeatherPictures.Plain),
            look = preferences.enum(LOOK, WeatherLook.Standard),
        )
    }
}

enum class ForecastContent(@param:StringRes val label: Int) {
    HoursAndDays(R.string.forecast_both),
    Hours(R.string.forecast_hours),
    Days(R.string.forecast_days),
}

data class ForecastOptions(
    override val style: WidgetStyle = WidgetStyle(),
    override val place: Place? = null,
    override val unit: TemperatureUnit = TemperatureUnit.Automatic,
    override val pictures: WeatherPictures = WeatherPictures.Plain,
    val content: ForecastContent = ForecastContent.HoursAndDays,
) : WeatherOptions<ForecastOptions> {
    override fun withStyle(style: WidgetStyle) = copy(style = style)

    override fun withPlace(place: Place) = copy(place = place)

    override fun withUnit(unit: TemperatureUnit) = copy(unit = unit)

    override fun withPictures(pictures: WeatherPictures) = copy(pictures = pictures)

    override fun toPreferences(): Preferences = toSharedPreferences().also { it[CONTENT] = content.name }

    companion object {
        private val CONTENT = stringPreferencesKey("forecast_content")

        fun from(preferences: Preferences) = ForecastOptions(
            style = WidgetStyle.from(preferences),
            place = readPlace(preferences),
            unit = preferences.enum(UNIT, TemperatureUnit.Automatic),
            pictures = preferences.enum(PICTURES, WeatherPictures.Plain),
            content = preferences.enum(CONTENT, ForecastContent.HoursAndDays),
        )
    }
}
