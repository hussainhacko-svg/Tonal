package io.github.hussainhacko_svg.tonal.design

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hussainhacko_svg.tonal.R

enum class WidgetTheme(@param:StringRes val label: Int) {
    System(R.string.theme_system),
    Light(R.string.theme_light),
    Dark(R.string.theme_dark),
}

/** A Material 3 container color and the color for content on top of it. */
data class ColorPair(@param:ColorRes val container: Int, @param:ColorRes val onContainer: Int)

enum class WidgetPalette(
    @param:StringRes val label: Int,
    private val system: ColorPair,
    private val light: ColorPair,
    private val dark: ColorPair,
) {
    WallpaperPrimary(
        R.string.palette_wallpaper_primary,
        ColorPair(R.color.wallpaper_primary_container, R.color.wallpaper_primary_on_container),
        ColorPair(R.color.wallpaper_primary_container_light, R.color.wallpaper_primary_on_container_light),
        ColorPair(R.color.wallpaper_primary_container_dark, R.color.wallpaper_primary_on_container_dark),
    ),
    WallpaperSecondary(
        R.string.palette_wallpaper_secondary,
        ColorPair(R.color.wallpaper_secondary_container, R.color.wallpaper_secondary_on_container),
        ColorPair(R.color.wallpaper_secondary_container_light, R.color.wallpaper_secondary_on_container_light),
        ColorPair(R.color.wallpaper_secondary_container_dark, R.color.wallpaper_secondary_on_container_dark),
    ),
    WallpaperTertiary(
        R.string.palette_wallpaper_tertiary,
        ColorPair(R.color.wallpaper_tertiary_container, R.color.wallpaper_tertiary_on_container),
        ColorPair(R.color.wallpaper_tertiary_container_light, R.color.wallpaper_tertiary_on_container_light),
        ColorPair(R.color.wallpaper_tertiary_container_dark, R.color.wallpaper_tertiary_on_container_dark),
    ),
    Violet(
        R.string.palette_violet,
        ColorPair(R.color.violet_container, R.color.violet_on_container),
        ColorPair(R.color.violet_container_light, R.color.violet_on_container_light),
        ColorPair(R.color.violet_container_dark, R.color.violet_on_container_dark),
    ),
    Rose(
        R.string.palette_rose,
        ColorPair(R.color.rose_container, R.color.rose_on_container),
        ColorPair(R.color.rose_container_light, R.color.rose_on_container_light),
        ColorPair(R.color.rose_container_dark, R.color.rose_on_container_dark),
    ),
    ;

    fun colors(theme: WidgetTheme): ColorPair = when (theme) {
        WidgetTheme.System -> system
        WidgetTheme.Light -> light
        WidgetTheme.Dark -> dark
    }
}

/** Appearance options that every widget shares. */
data class WidgetStyle(
    val palette: WidgetPalette = WidgetPalette.WallpaperPrimary,
    val theme: WidgetTheme = WidgetTheme.System,
    private val requestedOpacity: Int = 100,
) {
    /** Background opacity in percent, never so low that text becomes hard to read. */
    val opacity: Int get() = requestedOpacity.coerceIn(minOpacity(theme), 100)

    fun writeTo(preferences: MutablePreferences) {
        preferences[PALETTE] = palette.name
        preferences[THEME] = theme.name
        preferences[OPACITY] = opacity
    }

    companion object {
        private val PALETTE = stringPreferencesKey("palette")
        private val THEME = stringPreferencesKey("theme")
        private val OPACITY = intPreferencesKey("opacity")

        /** Lowest opacity that keeps 4.5:1 text contrast on any wallpaper. Checked by ContrastTest. */
        fun minOpacity(theme: WidgetTheme): Int = if (theme == WidgetTheme.Light) 60 else 90

        fun from(preferences: Preferences) = WidgetStyle(
            palette = WidgetPalette.entries.find { it.name == preferences[PALETTE] }
                ?: WidgetPalette.WallpaperPrimary,
            theme = WidgetTheme.entries.find { it.name == preferences[THEME] } ?: WidgetTheme.System,
            requestedOpacity = preferences[OPACITY] ?: 100,
        )
    }
}
