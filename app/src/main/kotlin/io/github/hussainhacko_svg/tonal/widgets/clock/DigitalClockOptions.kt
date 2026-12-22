package io.github.hussainhacko_svg.tonal.widgets.clock

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import io.github.hussainhacko_svg.tonal.design.WidgetStyle

data class DigitalClockOptions(
    val style: WidgetStyle = WidgetStyle(),
    val showDate: Boolean = true,
) {
    fun toPreferences(): Preferences = mutablePreferencesOf().also {
        style.writeTo(it)
        it[SHOW_DATE] = showDate
    }

    companion object {
        private val SHOW_DATE = booleanPreferencesKey("show_date")

        fun from(preferences: Preferences) = DigitalClockOptions(
            style = WidgetStyle.from(preferences),
            showDate = preferences[SHOW_DATE] ?: true,
        )
    }
}
