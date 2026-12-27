package io.github.hussainhacko_svg.tonal.widgets

import android.content.Context
import androidx.glance.appwidget.updateAll
import io.github.hussainhacko_svg.tonal.widgets.battery.refreshBatteryWidgets
import io.github.hussainhacko_svg.tonal.widgets.calendar.refreshCalendars
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.updateWeatherWidgets

/**
 * Redraws widgets that contain the app's own words, because Android does not tell receivers when
 * only the app's language changes. Also calendars, in case Android held back the news of a new day.
 */
suspend fun redrawWidgets(context: Context) {
    AppLocale.refresh(context)
    refreshBatteryWidgets(context.applicationContext)
    refreshCalendars(context.applicationContext)
    updateWeatherWidgets(context.applicationContext)
    // After a stopped app is updated, a launcher can keep only the initial layout. These
    // self-updating views have no periodic work that would replace it with the saved options.
    DigitalClock().updateAll(context.applicationContext)
    AnalogClock().updateAll(context.applicationContext)
    DateWidget().updateAll(context.applicationContext)
}
