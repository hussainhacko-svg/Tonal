package io.github.hussainhacko_svg.tonal.widgets

import android.content.Context
import io.github.hussainhacko_svg.tonal.widgets.battery.refreshBatteryWidgets
import io.github.hussainhacko_svg.tonal.widgets.weather.updateWeatherWidgets

/** Redraws widgets that contain the app's own words. Android does not tell receivers when only the app's language changes. */
suspend fun redrawWidgets(context: Context) {
    AppLocale.refresh(context)
    refreshBatteryWidgets(context.applicationContext)
    updateWeatherWidgets(context.applicationContext)
}
