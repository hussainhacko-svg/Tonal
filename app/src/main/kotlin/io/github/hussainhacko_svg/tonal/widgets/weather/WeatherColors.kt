package io.github.hussainhacko_svg.tonal.widgets.weather

import android.view.View
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.AndroidRemoteViews
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.StyledIcon
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import kotlin.math.abs

enum class WeatherPictures(@param:StringRes val label: Int) {
    Plain(R.string.pictures_plain),
    Color(R.string.pictures_color),
}

/** The kind of pictures in the widget being drawn. */
internal val LocalWeatherPictures = compositionLocalOf { WeatherPictures.Plain }

/** Contrast that pictures need. Text needs more. */
internal const val PICTURE_CONTRAST = 3.0

/** The grade at which colors look most like themselves. */
private const val VIVID = 70

/** The most vivid grade of [family] that is clear on the background, in dark mode too. */
internal fun WidgetStyle.pictureColor(family: ColorFamily): WidgetColor {
    // The wallpaper decides what is behind the picture, so it is as light or dark as the text.
    if (opacity < 50) return WidgetColor(family, if (shownText.isLight) 80 else 40)
    val grade = WidgetColor.GRADES.filter { pictureContrast(it) >= PICTURE_CONTRAST }.minByOrNull { abs(it - VIVID) }
        ?: WidgetColor.GRADES.maxBy(::pictureContrast)
    return WidgetColor(family, grade)
}

/** The least contrast of [grade] with any part of the background. */
internal fun WidgetStyle.pictureContrast(grade: Int): Double {
    val behind = listOfNotNull(background.grade, shownSecondColor.grade.takeIf { gradient != GradientDirection.None })
    return behind.minOf {
        val inDark = WidgetColor.contrast(WidgetColor.darkGrade(grade), WidgetColor.darkGrade(it))
        WidgetColor.contrast(grade, it).let { light -> if (swapsInDark) minOf(light, inDark) else light }
    }
}

/** A picture in two colors. The [detail] is behind the [main] part. */
private class Parts(
    @param:DrawableRes val main: Int,
    val mainColor: ColorFamily,
    @param:DrawableRes val detail: Int? = null,
    val detailColor: ColorFamily = mainColor,
)

private fun WeatherCondition.parts(isDay: Boolean, sun: ColorFamily): Parts {
    fun cloud(@DrawableRes detail: Int, color: ColorFamily) = Parts(R.drawable.weather_part_cloud_high, ColorFamily.Gray, detail, color)
    return when (this) {
        WeatherCondition.Clear ->
            if (isDay) Parts(R.drawable.weather_clear_day, sun) else Parts(R.drawable.weather_clear_night, ColorFamily.Purple)
        WeatherCondition.MostlyClear, WeatherCondition.PartlyCloudy -> Parts(
            main = R.drawable.weather_part_cloud_low,
            mainColor = ColorFamily.Gray,
            detail = if (isDay) R.drawable.weather_part_sun else R.drawable.weather_part_moon,
            detailColor = if (isDay) sun else ColorFamily.Purple,
        )
        WeatherCondition.Cloudy ->
            Parts(R.drawable.weather_part_cloud_low, ColorFamily.Gray, R.drawable.weather_part_cloud_back, ColorFamily.Blue)
        WeatherCondition.Fog -> Parts(R.drawable.weather_part_cloud_fog, ColorFamily.Gray, R.drawable.weather_part_fog, ColorFamily.Teal)
        WeatherCondition.Drizzle -> cloud(R.drawable.weather_part_drizzle, ColorFamily.Blue)
        WeatherCondition.Rain, WeatherCondition.Showers -> cloud(R.drawable.weather_part_rain, ColorFamily.Blue)
        WeatherCondition.FreezingRain -> cloud(R.drawable.weather_part_sleet, ColorFamily.Teal)
        WeatherCondition.Snow -> cloud(R.drawable.weather_part_snow, ColorFamily.Teal)
        WeatherCondition.Thunderstorm -> cloud(R.drawable.weather_part_thunder, sun)
    }
}

/** The picture for a weather [code], in one color or in several. */
@Composable
internal fun WeatherPicture(code: Int, isDay: Boolean, style: WidgetStyle, modifier: GlanceModifier) {
    val condition = WeatherCondition.of(code)
    if (LocalWeatherPictures.current == WeatherPictures.Plain) {
        StyledIcon(condition.icon(isDay), style, style.shownText, modifier)
        return
    }
    // Dark yellow looks brown, so a light background gets an orange sun.
    val sun = if (style.pictureColor(ColorFamily.Yellow).isLight) ColorFamily.Yellow else ColorFamily.Orange
    val parts = condition.parts(isDay, sun)
    val views = RemoteViews(LocalContext.current.packageName, R.layout.weather_color_picture).apply {
        setImageViewResource(R.id.weather_main, parts.main)
        style.pictureColor(parts.mainColor).applyTo(this, R.id.weather_main, "setColorFilter", style.swapsInDark)
        setViewVisibility(R.id.weather_detail, if (parts.detail == null) View.GONE else View.VISIBLE)
        parts.detail?.let {
            setImageViewResource(R.id.weather_detail, it)
            style.pictureColor(parts.detailColor).applyTo(this, R.id.weather_detail, "setColorFilter", style.swapsInDark)
        }
    }
    AndroidRemoteViews(views, modifier)
}
