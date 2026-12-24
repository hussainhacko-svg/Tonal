package io.github.hussainhacko_svg.tonal.design

import android.content.Context
import android.content.res.ColorStateList
import android.widget.RemoteViews
import androidx.annotation.ColorRes
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.core.graphics.ColorUtils
import io.github.hussainhacko_svg.tonal.R
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Color resources of one wallpaper color, in the order of [WidgetColor.GRADES]. The adaptive ones
 * swap to [WidgetColor.darkGrade] in dark mode.
 */
class WallpaperColors(@param:ColorRes val fixed: List<Int>, @param:ColorRes val adaptive: List<Int>)

/** The colors people can choose from. Each comes in every grade. */
enum class ColorFamily(
    @param:StringRes val label: Int,
    val wallpaper: WallpaperColors? = null,
    val hue: Float = 0f,
    val chroma: Float = 0f,
) {
    WallpaperPrimary(
        R.string.color_wallpaper_primary,
        wallpaper = WallpaperColors(
            fixed = listOf(android.R.color.system_accent1_10, android.R.color.system_accent1_50, android.R.color.system_accent1_100, android.R.color.system_accent1_200, android.R.color.system_accent1_300,
                android.R.color.system_accent1_400, android.R.color.system_accent1_600, android.R.color.system_accent1_700, android.R.color.system_accent1_800, android.R.color.system_accent1_900),
            adaptive = listOf(R.color.wallpaper_primary_99, R.color.wallpaper_primary_95, R.color.wallpaper_primary_90, R.color.wallpaper_primary_80, R.color.wallpaper_primary_70,
                R.color.wallpaper_primary_60, R.color.wallpaper_primary_40, R.color.wallpaper_primary_30, R.color.wallpaper_primary_20, R.color.wallpaper_primary_10),
        ),
    ),
    WallpaperSecondary(
        R.string.color_wallpaper_secondary,
        wallpaper = WallpaperColors(
            fixed = listOf(android.R.color.system_accent2_10, android.R.color.system_accent2_50, android.R.color.system_accent2_100, android.R.color.system_accent2_200, android.R.color.system_accent2_300,
                android.R.color.system_accent2_400, android.R.color.system_accent2_600, android.R.color.system_accent2_700, android.R.color.system_accent2_800, android.R.color.system_accent2_900),
            adaptive = listOf(R.color.wallpaper_secondary_99, R.color.wallpaper_secondary_95, R.color.wallpaper_secondary_90, R.color.wallpaper_secondary_80, R.color.wallpaper_secondary_70,
                R.color.wallpaper_secondary_60, R.color.wallpaper_secondary_40, R.color.wallpaper_secondary_30, R.color.wallpaper_secondary_20, R.color.wallpaper_secondary_10),
        ),
    ),
    WallpaperTertiary(
        R.string.color_wallpaper_tertiary,
        wallpaper = WallpaperColors(
            fixed = listOf(android.R.color.system_accent3_10, android.R.color.system_accent3_50, android.R.color.system_accent3_100, android.R.color.system_accent3_200, android.R.color.system_accent3_300,
                android.R.color.system_accent3_400, android.R.color.system_accent3_600, android.R.color.system_accent3_700, android.R.color.system_accent3_800, android.R.color.system_accent3_900),
            adaptive = listOf(R.color.wallpaper_tertiary_99, R.color.wallpaper_tertiary_95, R.color.wallpaper_tertiary_90, R.color.wallpaper_tertiary_80, R.color.wallpaper_tertiary_70,
                R.color.wallpaper_tertiary_60, R.color.wallpaper_tertiary_40, R.color.wallpaper_tertiary_30, R.color.wallpaper_tertiary_20, R.color.wallpaper_tertiary_10),
        ),
    ),
    Gray(R.string.color_gray, hue = 0f, chroma = 0f),
    Red(R.string.color_red, hue = 25f, chroma = 60f),
    Orange(R.string.color_orange, hue = 55f, chroma = 60f),
    Yellow(R.string.color_yellow, hue = 95f, chroma = 60f),
    Green(R.string.color_green, hue = 145f, chroma = 48f),
    Teal(R.string.color_teal, hue = 195f, chroma = 40f),
    Blue(R.string.color_blue, hue = 262f, chroma = 56f),
    Purple(R.string.color_purple, hue = 305f, chroma = 52f),
    Pink(R.string.color_pink, hue = 350f, chroma = 52f),
}

/** One grade of a color. A grade is a Material 3 tone, from 0 (black) to 100 (white). */
data class WidgetColor(val family: ColorFamily, val grade: Int) {
    val isLight: Boolean get() = grade >= 60

    fun withGrade(grade: Int) = copy(grade = grade)

    /** Applies this color through a RemoteViews method that takes a color. */
    fun applyTo(views: RemoteViews, @IdRes viewId: Int, method: String, adaptsToDark: Boolean) {
        val index = GRADES.indexOf(grade)
        when (val wallpaper = family.wallpaper) {
            null -> views.setColorInt(viewId, method, toArgb(grade), toArgb(if (adaptsToDark) darkGrade(grade) else grade))
            else -> views.setColor(viewId, method, (if (adaptsToDark) wallpaper.adaptive else wallpaper.fixed)[index])
        }
    }

    /** Like [applyTo], for methods that take a ColorStateList, such as tints. */
    fun applyTintTo(views: RemoteViews, @IdRes viewId: Int, method: String, adaptsToDark: Boolean) {
        when (val wallpaper = family.wallpaper) {
            null -> views.setColorStateList(
                viewId,
                method,
                ColorStateList.valueOf(toArgb(grade)),
                ColorStateList.valueOf(toArgb(if (adaptsToDark) darkGrade(grade) else grade)),
            )
            else -> views.setColorStateList(
                viewId,
                method,
                (if (adaptsToDark) wallpaper.adaptive else wallpaper.fixed)[GRADES.indexOf(grade)],
            )
        }
    }

    /** The color as shown in light mode. */
    fun toArgb(context: Context): Int =
        family.wallpaper?.let { context.getColor(it.fixed[GRADES.indexOf(grade)]) } ?: toArgb(grade)

    private fun toArgb(grade: Int) = ColorUtils.M3HCTToColor(family.hue, family.chroma, grade.toFloat())

    override fun toString() = "${family.name}:$grade"

    companion object {
        /** From lightest to darkest. 50 is missing because no text is readable enough on it. */
        val GRADES = listOf(99, 95, 90, 80, 70, 60, 40, 30, 20, 10)

        const val READABLE = 4.5

        fun parse(text: String?): WidgetColor? {
            val (name, grade) = text?.split(':')?.takeIf { it.size == 2 } ?: return null
            val family = ColorFamily.entries.find { it.name == name } ?: return null
            return grade.toIntOrNull()?.takeIf { it in GRADES }?.let { WidgetColor(family, it) }
        }

        /** The grade used in dark mode by a widget that adapts to it. */
        fun darkGrade(grade: Int): Int = when (grade) {
            99 -> 10
            95 -> 20
            90 -> 30
            80 -> 20
            70, 60 -> 10
            40, 30 -> 80
            20 -> 90
            else -> 95
        }

        fun isReadable(text: Int, background: Int): Boolean = contrast(text, background) >= READABLE

        /** Contrast between two tones, which depends only on their lightness. */
        fun contrast(first: Int, second: Int): Double {
            val a = luminance(first)
            val b = luminance(second)
            return (max(a, b) + 0.05) / (min(a, b) + 0.05)
        }

        private fun luminance(tone: Int): Double =
            if (tone > 8) ((tone + 16) / 116.0).pow(3) else tone / 903.3
    }
}
