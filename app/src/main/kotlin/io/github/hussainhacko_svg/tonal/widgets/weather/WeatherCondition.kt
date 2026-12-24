package io.github.hussainhacko_svg.tonal.widgets.weather

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.hussainhacko_svg.tonal.R

/** Kinds of weather that get their own words and icon. */
enum class WeatherCondition(
    @param:StringRes val label: Int,
    @param:DrawableRes private val dayIcon: Int,
    @param:DrawableRes private val nightIcon: Int = dayIcon,
) {
    Clear(R.string.weather_clear, R.drawable.weather_clear_day, R.drawable.weather_clear_night),
    MostlyClear(R.string.weather_mostly_clear, R.drawable.weather_partly_day, R.drawable.weather_partly_night),
    PartlyCloudy(R.string.weather_partly_cloudy, R.drawable.weather_partly_day, R.drawable.weather_partly_night),
    Cloudy(R.string.weather_cloudy, R.drawable.weather_cloudy),
    Fog(R.string.weather_fog, R.drawable.weather_fog),
    Drizzle(R.string.weather_drizzle, R.drawable.weather_drizzle),
    Rain(R.string.weather_rain, R.drawable.weather_rain),
    FreezingRain(R.string.weather_freezing_rain, R.drawable.weather_sleet),
    Showers(R.string.weather_showers, R.drawable.weather_rain),
    Snow(R.string.weather_snow, R.drawable.weather_snow),
    Thunderstorm(R.string.weather_thunderstorm, R.drawable.weather_thunder),
    ;

    @DrawableRes
    fun icon(isDay: Boolean): Int = if (isDay) dayIcon else nightIcon

    companion object {
        /** Open-Meteo uses the WMO's weather codes. An unknown code is shown as clouds, the most neutral picture. */
        fun of(code: Int): WeatherCondition = when (code) {
            0 -> Clear
            1 -> MostlyClear
            2 -> PartlyCloudy
            45, 48 -> Fog
            51, 53, 55 -> Drizzle
            56, 57, 66, 67 -> FreezingRain
            61, 63, 65 -> Rain
            80, 81, 82 -> Showers
            71, 73, 75, 77, 85, 86 -> Snow
            95, 96, 97, 99 -> Thunderstorm
            else -> Cloudy
        }
    }
}
