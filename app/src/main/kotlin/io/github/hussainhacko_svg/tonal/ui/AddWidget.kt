package io.github.hussainhacko_svg.tonal.ui

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.ui.unit.DpSize
import androidx.core.net.toUri
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val KIND = "kind"
private const val OPTIONS = "options"

/**
 * Asks the launcher to place a widget with these options. False if the launcher cannot do that. A
 * launcher that places the widget but never says so leaves it with the default style.
 */
suspend fun requestPin(context: Context, kind: WidgetKind, options: WidgetOptions<*>, previewSize: DpSize): Boolean {
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return false
    // Glance can ask by itself, but draws the picture for the launcher at the smallest size.
    val preview = kind.newWidget().picture(context, options.toPreferences(), previewSize)
    // Mutable, because the launcher adds which widget it is.
    val callback = PendingIntent.getBroadcast(
        context, 0, addedIntent(context, kind, options), PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_ONE_SHOT,
    )
    return try {
        manager.requestPinAppWidget(
            ComponentName(context, kind.receiver),
            Bundle().apply { putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, preview) },
            callback,
        )
    } catch (_: IllegalStateException) {
        // The phone may have locked or the app left the foreground while drawing the preview.
        false
    }
}

/** Extras alone cannot distinguish two pending placements of the same kind with different styles. */
internal fun addedIntent(context: Context, kind: WidgetKind, options: WidgetOptions<*>): Intent =
    Intent(context, WidgetAddedReceiver::class.java)
        .setData("tonal://added/${kind.name}/${UUID.randomUUID()}".toUri())
        .putExtra(KIND, kind.name)
        .putExtra(OPTIONS, options.toPreferences().toBundle())

/** Hears from the launcher that a widget was placed, and gives it the chosen options. */
class WidgetAddedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val kind = WidgetKind.entries.find { it.name == intent.getStringExtra(KIND) } ?: return
        val options = intent.getBundleExtra(OPTIONS) ?: return
        val provider = AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)?.provider
        if (provider != ComponentName(context, kind.receiver)) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val id = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
                // Keeps what the options say nothing about, such as a place that was already chosen.
                updateAppWidgetState(context, id) { options.writeTo(it) }
                kind.newWidget().update(context, id)
            } finally {
                pending.finish()
            }
        }
    }
}

internal fun Preferences.toBundle(): Bundle = Bundle().also {
    for ((key, value) in asMap()) {
        when (value) {
            is String -> it.putString(key.name, value)
            is Int -> it.putInt(key.name, value)
            is Boolean -> it.putBoolean(key.name, value)
            else -> error("Cannot pass on ${key.name}")
        }
    }
}

internal fun Bundle.writeTo(preferences: MutablePreferences) {
    for (name in keySet()) {
        @Suppress("DEPRECATION") // The replacement needs the type in advance.
        when (val value = get(name)) {
            is String -> preferences[stringPreferencesKey(name)] = value
            is Int -> preferences[intPreferencesKey(name)] = value
            is Boolean -> preferences[booleanPreferencesKey(name)] = value
        }
    }
}
