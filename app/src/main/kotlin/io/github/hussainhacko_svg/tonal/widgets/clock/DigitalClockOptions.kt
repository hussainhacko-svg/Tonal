package io.github.hussainhacko_svg.tonal.widgets.clock

import androidx.annotation.StringRes
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.enum
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions

enum class DigitalLook(@param:StringRes val label: Int) {
    Standard(R.string.digital_look_standard),
    Stacked(R.string.digital_look_stacked),
    LargeHours(R.string.digital_look_large_hours),
    Tiles(R.string.digital_look_tiles),
}

data class DigitalClockOptions(
    override val style: WidgetStyle = WidgetStyle(),
    val showDate: Boolean = true,
    val look: DigitalLook = DigitalLook.Standard,
) : WidgetOptions<DigitalClockOptions> {
    override fun withStyle(style: WidgetStyle) = copy(style = style)

    override fun toPreferences(): Preferences = mutablePreferencesOf().also {
        style.writeTo(it)
        it[SHOW_DATE] = showDate
        it[LOOK] = look.name
    }

    companion object {
        private val SHOW_DATE = booleanPreferencesKey("show_date")
        private val LOOK = stringPreferencesKey("digital_look")

        fun from(preferences: Preferences) = DigitalClockOptions(
            style = WidgetStyle.from(preferences),
            showDate = preferences[SHOW_DATE] ?: true,
            look = preferences.enum(LOOK, DigitalLook.Standard),
        )
    }
}
