package io.github.hussainhacko_svg.tonal.widgets.calendar

import androidx.annotation.StringRes
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.enum
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import java.time.DayOfWeek

enum class CalendarLook(@param:StringRes val label: Int) {
    Month(R.string.calendar_look_month),
    Split(R.string.calendar_look_split),
    Tiles(R.string.calendar_look_tiles),
    Week(R.string.calendar_look_week),
    Dots(R.string.calendar_look_dots),
}

/** The usual first days of the week. Null follows the phone's region. */
enum class FirstDay(@param:StringRes val label: Int, val day: DayOfWeek?) {
    Automatic(R.string.first_day_auto, null),
    Saturday(R.string.first_day_saturday, DayOfWeek.SATURDAY),
    Sunday(R.string.first_day_sunday, DayOfWeek.SUNDAY),
    Monday(R.string.first_day_monday, DayOfWeek.MONDAY),
}

data class CalendarOptions(
    override val style: WidgetStyle = WidgetStyle(),
    val look: CalendarLook = CalendarLook.Month,
    val firstDay: FirstDay = FirstDay.Automatic,
) : WidgetOptions<CalendarOptions> {
    override fun withStyle(style: WidgetStyle) = copy(style = style)

    override fun toPreferences(): Preferences = mutablePreferencesOf().also {
        style.writeTo(it)
        it[LOOK] = look.name
        it[FIRST_DAY] = firstDay.name
    }

    companion object {
        private val LOOK = stringPreferencesKey("calendar_look")
        private val FIRST_DAY = stringPreferencesKey("first_day")

        fun from(preferences: Preferences) = CalendarOptions(
            style = WidgetStyle.from(preferences),
            look = preferences.enum(LOOK, CalendarLook.Month),
            firstDay = preferences.enum(FIRST_DAY, FirstDay.Automatic),
        )
    }
}
