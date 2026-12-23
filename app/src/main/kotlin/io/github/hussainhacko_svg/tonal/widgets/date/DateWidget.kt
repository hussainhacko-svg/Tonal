package io.github.hussainhacko_svg.tonal.widgets.date

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.IdRes
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.layout.fillMaxSize
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.design.setSpokenClock
import io.github.hussainhacko_svg.tonal.design.setStyledClock
import io.github.hussainhacko_svg.tonal.widgets.LocalizedWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.SystemLocale
import io.github.hussainhacko_svg.tonal.widgets.loadWidgetState
import java.util.Locale

class DateWidgetReceiver : LocalizedWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DateWidget()
}

class DateWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = loadWidgetState(context, id)
        provideContent {
            val state = currentState<Preferences>().takeIf { it.asMap().isNotEmpty() } ?: initial
            DateContent(DateWidgetOptions.from(state), SystemLocale.current)
        }
    }
}

@Composable
private fun DateContent(options: DateWidgetOptions, locale: Locale) {
    val context = LocalContext.current
    val size = LocalSize.current
    // Not a Glance action: Glance adds a data URI, and then no calendar app matches the intent.
    val openCalendar = PendingIntent.getActivity(
        context,
        0,
        Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    WidgetSurface(options.style, openCalendar) { space ->
        val lines = dateLines(size, space.height, options.showWeekday)
        AndroidRemoteViews(
            remoteViews = dateViews(context, options.style, lines, locale)
                .apply { setOnClickPendingIntent(R.id.date_root, openCalendar) },
            modifier = GlanceModifier.fillMaxSize(),
        )
    }
}

/** The launcher formats the text, so [locale] must be the system language, not the app's. */
private fun dateViews(context: Context, style: WidgetStyle, lines: DateLines, locale: Locale) =
    RemoteViews(context.packageName, R.layout.date_widget).apply {
        fun setLine(@IdRes slot: Int, color: WidgetColor, fields: String?) {
            setViewVisibility(slot, if (fields == null) View.GONE else View.VISIBLE)
            if (fields == null) return
            val pattern = DateFormat.getBestDateTimePattern(locale, fields)
            setStyledClock(context, slot, style, color, pattern, pattern)
        }
        setLine(R.id.date_top, style.shownAccent, lines.top)
        setLine(R.id.date_main, style.shownText, lines.main)
        setLine(R.id.date_bottom, style.shownAccent, lines.bottom)
        // Always the full date, even when there is no room to show all of it.
        val spoken = DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM")
        setSpokenClock(spoken, spoken)
    }
