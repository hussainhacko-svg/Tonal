package io.github.hussainhacko_svg.tonal.widgets

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/** For widgets that show words, dates or numbers. The manifest must list ACTION_LOCALE_CHANGED. */
abstract class LocalizedWidgetReceiver : GlanceAppWidgetReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_LOCALE_CHANGED) {
            SystemLocale.refresh()
            AppLocale.refresh(context)
        }
        super.onReceive(context, intent)
    }
}
