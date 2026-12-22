package io.github.hussainhacko_svg.tonal.widgets.clock

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.text.SpannableString
import android.text.Spanned
import android.text.format.DateFormat
import android.text.style.RelativeSizeSpan
import android.view.View
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.layout.fillMaxSize
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.widgets.SystemLocale
import java.util.Locale

private val WIDE = 200.dp
private val TALL = 120.dp

class DigitalClockReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DigitalClock()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_LOCALE_CHANGED) SystemLocale.refresh()
        super.onReceive(context, intent)
    }
}

class DigitalClock : GlanceAppWidget() {
    // The launcher picks the best fit while resizing, without waking the app.
    override val sizeMode = SizeMode.Responsive(
        setOf(DpSize(100.dp, 40.dp), DpSize(WIDE, 40.dp), DpSize(100.dp, TALL), DpSize(WIDE, TALL)),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) = provideContent {
        DigitalClockContent(DigitalClockOptions.from(currentState<Preferences>()), SystemLocale.current)
    }
}

@Composable
private fun DigitalClockContent(options: DigitalClockOptions, locale: Locale) {
    val size = LocalSize.current
    val context = LocalContext.current
    // Not a Glance action: Glance adds a data URI, and then no clock app matches the intent.
    val openClockApp = PendingIntent.getActivity(
        context,
        0,
        Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    WidgetSurface(options.style, openClockApp) {
        AndroidRemoteViews(
            remoteViews = clockViews(
                context = context,
                options = options,
                locale = locale,
                wide = size.width >= WIDE,
                tall = size.height >= TALL,
            ).apply { setOnClickPendingIntent(R.id.clock_root, openClockApp) },
            modifier = GlanceModifier.fillMaxSize(),
        )
    }
}

/**
 * Uses TextClock, which the launcher keeps up to date by itself. The launcher also formats the
 * text, so [locale] must be the system language rather than the app's.
 */
private fun clockViews(
    context: Context,
    options: DigitalClockOptions,
    locale: Locale,
    wide: Boolean,
    tall: Boolean,
): RemoteViews {
    val pattern12 = DateFormat.getBestDateTimePattern(locale, "hm")
    val pattern24 = DateFormat.getBestDateTimePattern(locale, "Hm")
    val isStacked = tall && !wide
    val color = options.style.palette.colors(options.style.theme).onContainer

    return RemoteViews(context.packageName, R.layout.digital_clock).apply {
        setInt(R.id.clock_time, "setMaxLines", if (isStacked) 2 else 1)
        setCharSequence(
            R.id.clock_time,
            "setFormat12Hour",
            when {
                isStacked -> stacked(pattern12)
                wide -> withSmallDayPeriod(pattern12)
                else -> withoutDayPeriod(pattern12)
            },
        )
        setCharSequence(R.id.clock_time, "setFormat24Hour", if (isStacked) stacked(pattern24) else pattern24)
        setColor(R.id.clock_time, "setTextColor", color)

        val datePattern = DateFormat.getBestDateTimePattern(locale, if (wide) "EEEEdMMMM" else "EEEdMMM")
        setViewVisibility(R.id.clock_date, if (tall && options.showDate) View.VISIBLE else View.GONE)
        setCharSequence(R.id.clock_date, "setFormat12Hour", datePattern)
        setCharSequence(R.id.clock_date, "setFormat24Hour", datePattern)
        setColor(R.id.clock_date, "setTextColor", color)
    }
}

private fun withSmallDayPeriod(pattern: String): CharSequence = SpannableString(pattern).apply {
    dayPeriodIndices(pattern).forEach {
        setSpan(RelativeSizeSpan(0.4f), it, it + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
}
