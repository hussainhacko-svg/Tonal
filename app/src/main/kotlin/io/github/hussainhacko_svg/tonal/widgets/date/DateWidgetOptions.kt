package io.github.hussainhacko_svg.tonal.widgets.date

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions

data class DateWidgetOptions(
    override val style: WidgetStyle = WidgetStyle(),
    val showWeekday: Boolean = true,
) : WidgetOptions<DateWidgetOptions> {
    override fun withStyle(style: WidgetStyle) = copy(style = style)

    override fun toPreferences(): Preferences = mutablePreferencesOf().also {
        style.writeTo(it)
        it[SHOW_WEEKDAY] = showWeekday
    }

    companion object {
        private val SHOW_WEEKDAY = booleanPreferencesKey("show_weekday")

        fun from(preferences: Preferences) = DateWidgetOptions(
            style = WidgetStyle.from(preferences),
            showWeekday = preferences[SHOW_WEEKDAY] ?: true,
        )
    }
}
