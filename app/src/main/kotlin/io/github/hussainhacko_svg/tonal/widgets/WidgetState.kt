package io.github.hussainhacko_svg.tonal.widgets

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import kotlinx.coroutines.flow.first

/**
 * Reads a widget's options. A widget without any is new: it gets a copy of the default style, so
 * changing the default later does not affect it.
 */
suspend fun loadWidgetState(context: Context, id: GlanceId): Preferences {
    val isPreview = GlanceAppWidgetManager(context).getAppWidgetId(id) <= 0
    val stored = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)
    if (isPreview || stored.asMap().isNotEmpty()) return stored
    val style = DefaultStyle.flow(context).first()
    return updateAppWidgetState(context, PreferencesGlanceStateDefinition, id) {
        it.toMutablePreferences().also(style::writeTo)
    }
}
