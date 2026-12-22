package io.github.hussainhacko_svg.tonal.widgets

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/** For widgets with text the launcher formats. The manifest must list ACTION_LOCALE_CHANGED. */
abstract class LocalizedWidgetReceiver : GlanceAppWidgetReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_LOCALE_CHANGED) SystemLocale.refresh()
        super.onReceive(context, intent)
    }
}
