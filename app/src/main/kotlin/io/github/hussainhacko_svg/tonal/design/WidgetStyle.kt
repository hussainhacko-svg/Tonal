package io.github.hussainhacko_svg.tonal.design

import android.content.Context
import androidx.annotation.DimenRes
import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.hussainhacko_svg.tonal.R
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Fonts that come with Android. Launchers do not load fonts bundled with an app. */
enum class WidgetFont(
    @param:StringRes val label: Int,
    val familyName: String,
    @param:LayoutRes val clockLayout: Int,
    @param:LayoutRes val textLayout: Int,
) {
    Phone(R.string.font_phone, "sans-serif-medium", R.layout.styled_clock_phone, R.layout.styled_text_phone),
    Heavy(R.string.font_heavy, "sans-serif-black", R.layout.styled_clock_heavy, R.layout.styled_text_heavy),
    Light(R.string.font_light, "sans-serif-light", R.layout.styled_clock_light, R.layout.styled_text_light),
    Condensed(R.string.font_condensed, "sans-serif-condensed-medium", R.layout.styled_clock_condensed, R.layout.styled_text_condensed),
    Serif(R.string.font_serif, "serif", R.layout.styled_clock_serif, R.layout.styled_text_serif),
    Mono(R.string.font_mono, "monospace", R.layout.styled_clock_mono, R.layout.styled_text_mono),
}

/** [level] selects the drawing in widget_gradient.xml. */
enum class GradientDirection(@param:StringRes val label: Int, val level: Int) {
    None(R.string.gradient_none, 0),
    Down(R.string.gradient_down, 1),
    Across(R.string.gradient_across, 2),
    Diagonal(R.string.gradient_diagonal, 3),
}

enum class WidgetCorners(@param:StringRes val label: Int, @param:DimenRes val radius: Int) {
    Square(R.string.corner_square, R.dimen.corner_square),
    Slight(R.string.corner_slight, R.dimen.corner_slight),
    System(R.string.corner_system, android.R.dimen.system_app_widget_background_radius),
    Round(R.string.corner_round, R.dimen.corner_round),
    Full(R.string.corner_full, R.dimen.corner_full),
}

enum class WidgetBorder(@param:StringRes val label: Int) {
    None(R.string.border_none),
    Thin(R.string.border_thin),
    Medium(R.string.border_medium),
    Thick(R.string.border_thick),
}

enum class WidgetAlignment(@param:StringRes val label: Int) {
    Start(R.string.align_start),
    Center(R.string.align_center),
    End(R.string.align_end),
}

/**
 * Appearance options that every widget shares.
 *
 * The chosen colors are kept as they are, even when a later choice makes them unusable. The
 * "shown" properties are what widgets must draw: always readable on the background.
 */
data class WidgetStyle(
    val background: WidgetColor = WidgetColor(ColorFamily.WallpaperPrimary, 90),
    val gradient: GradientDirection = GradientDirection.None,
    val secondColor: WidgetColor = WidgetColor(ColorFamily.WallpaperTertiary, 80),
    val opacity: Int = 100,
    val adaptsToDark: Boolean = true,
    val font: WidgetFont = WidgetFont.Phone,
    /** Null picks a color that suits the background. */
    val text: WidgetColor? = null,
    /** For less important text. Null uses the main text color. */
    val accent: WidgetColor? = null,
    val textSize: Int = 100,
    val alignment: WidgetAlignment = WidgetAlignment.Center,
    val corners: WidgetCorners = WidgetCorners.System,
    val border: WidgetBorder = WidgetBorder.None,
    val borderColor: WidgetColor = WidgetColor(ColorFamily.WallpaperPrimary, 40),
) {
    /** The text is seen mostly against the wallpaper, so the background color does not limit it. */
    private val isClear: Boolean get() = opacity < 50

    /** Dark backgrounds already suit dark mode, and the wallpaper does not change with it. */
    val canAdaptToDark: Boolean get() = background.isLight && !isClear

    val swapsInDark: Boolean get() = adaptsToDark && canAdaptToDark

    /** Both gradient colors are light or both are dark; otherwise no text would suit the whole. */
    val secondGrades: List<Int> get() = WidgetColor.GRADES.filter { (it >= 60) == background.isLight }

    val shownSecondColor: WidgetColor
        get() = if (secondColor.grade in secondGrades) {
            secondColor
        } else {
            secondColor.withGrade(if (background.isLight) 80 else 30)
        }

    val textGrades: List<Int> get() = WidgetColor.GRADES.filter(::isReadable)

    /** On a clear background, near-white is the safest guess, as launchers do for icon labels. */
    val shownText: WidgetColor
        get() = readable(
            text ?: background.withGrade(
                when {
                    isClear -> 99
                    background.isLight -> 10
                    else -> 90
                },
            ),
        )

    val shownAccent: WidgetColor get() = accent?.let(::readable) ?: shownText

    /**
     * For an area that must stand out a little from the background, such as a clock face. All text
     * is readable on it, in dark mode too. The only exception is a clear background with light and
     * dark text together, where it is the best compromise.
     */
    val panel: WidgetColor get() = panel(PANEL_DISTANCE)

    /** Like [panel], but as different from the background as the text allows, to be seen clearly. */
    val strongPanel: WidgetColor get() = panel(STRONG_PANEL_DISTANCE)

    /** For text on an area filled with [shownAccent], such as today in a calendar. */
    val onAccent: WidgetColor
        get() = background.withGrade(
            WidgetColor.GRADES.filter { contrast(shownAccent.grade, it) >= WidgetColor.READABLE }
                .minByOrNull { abs(it - background.grade) }
                ?: WidgetColor.GRADES.maxBy { contrast(shownAccent.grade, it) },
        )

    /** The lowest contrast in light and dark mode. */
    private fun contrast(text: Int, grade: Int): Double {
        val inLight = WidgetColor.contrast(text, grade)
        return if (swapsInDark) minOf(inLight, WidgetColor.contrast(WidgetColor.darkGrade(text), WidgetColor.darkGrade(grade))) else inLight
    }

    private fun panel(distance: Int): WidgetColor {
        fun contrast(grade: Int) = minOf(contrast(shownText.grade, grade), contrast(shownAccent.grade, grade))
        val grade = WidgetColor.GRADES.filter { it != background.grade && contrast(it) >= WidgetColor.READABLE }
            .minByOrNull { abs(abs(it - background.grade) - distance) }
            ?: background.grade.takeIf { contrast(it) >= WidgetColor.READABLE }
            ?: WidgetColor.GRADES.maxBy(::contrast)
        return background.withGrade(grade)
    }

    /** Selects the drawing in widget_border.xml. */
    val borderLevel: Int
        get() = if (border == WidgetBorder.None) 0 else corners.ordinal * 3 + border.ordinal

    /** Whether the wallpaper can show through enough to make text hard to read. */
    val dependsOnWallpaper: Boolean get() = opacity < if (background.isLight && !adaptsToDark) 60 else 90

    private fun isReadable(grade: Int) = isClear || WidgetColor.isReadable(grade, background.grade) &&
        (gradient == GradientDirection.None || WidgetColor.isReadable(grade, shownSecondColor.grade))

    private fun readable(color: WidgetColor): WidgetColor =
        if (isReadable(color.grade)) color else color.withGrade(if (background.isLight) 10 else 99)

    fun writeTo(preferences: MutablePreferences) {
        preferences[BACKGROUND] = background.toString()
        preferences[GRADIENT] = gradient.name
        preferences[SECOND_COLOR] = secondColor.toString()
        preferences[OPACITY] = opacity
        preferences[ADAPTS_TO_DARK] = adaptsToDark
        preferences[FONT] = font.name
        preferences[TEXT] = text?.toString().orEmpty()
        preferences[ACCENT] = accent?.toString().orEmpty()
        preferences[TEXT_SIZE] = textSize
        preferences[ALIGNMENT] = alignment.name
        preferences[CORNERS] = corners.name
        preferences[BORDER] = border.name
        preferences[BORDER_COLOR] = borderColor.toString()
    }

    companion object {
        const val MIN_TEXT_SIZE = 50

        /** How many tones a panel ideally differs from the background. */
        private const val PANEL_DISTANCE = 9
        private const val STRONG_PANEL_DISTANCE = 30

        private val BACKGROUND = stringPreferencesKey("background")
        private val GRADIENT = stringPreferencesKey("gradient")
        private val SECOND_COLOR = stringPreferencesKey("second_color")
        private val OPACITY = intPreferencesKey("opacity")
        private val ADAPTS_TO_DARK = booleanPreferencesKey("adapts_to_dark")
        private val FONT = stringPreferencesKey("font")
        private val TEXT = stringPreferencesKey("text")
        private val ACCENT = stringPreferencesKey("accent")
        private val TEXT_SIZE = intPreferencesKey("text_size")
        private val ALIGNMENT = stringPreferencesKey("alignment")
        private val CORNERS = stringPreferencesKey("corners")
        private val BORDER = stringPreferencesKey("border")
        private val BORDER_COLOR = stringPreferencesKey("border_color")

        fun from(preferences: Preferences): WidgetStyle {
            val default = WidgetStyle()
            return WidgetStyle(
                background = WidgetColor.parse(preferences[BACKGROUND]) ?: default.background,
                gradient = preferences.enum(GRADIENT, default.gradient),
                secondColor = WidgetColor.parse(preferences[SECOND_COLOR]) ?: default.secondColor,
                opacity = (preferences[OPACITY] ?: default.opacity).coerceIn(0, 100),
                adaptsToDark = preferences[ADAPTS_TO_DARK] ?: default.adaptsToDark,
                font = preferences.enum(FONT, default.font),
                text = WidgetColor.parse(preferences[TEXT]),
                accent = WidgetColor.parse(preferences[ACCENT]),
                textSize = (preferences[TEXT_SIZE] ?: default.textSize).coerceIn(MIN_TEXT_SIZE, 100),
                alignment = preferences.enum(ALIGNMENT, default.alignment),
                corners = preferences.enum(CORNERS, default.corners),
                border = preferences.enum(BORDER, default.border),
                borderColor = WidgetColor.parse(preferences[BORDER_COLOR]) ?: default.borderColor,
            )
        }
    }
}

private val Context.defaultStyleStore by preferencesDataStore("default_style")

/** The style that newly added widgets start with. */
object DefaultStyle {
    fun flow(context: Context): Flow<WidgetStyle> = context.defaultStyleStore.data.map(WidgetStyle::from)

    suspend fun save(context: Context, style: WidgetStyle) {
        context.defaultStyleStore.updateData { it.toMutablePreferences().also(style::writeTo) }
    }
}
