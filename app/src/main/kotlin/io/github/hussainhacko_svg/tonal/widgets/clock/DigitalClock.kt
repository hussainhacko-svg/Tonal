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
import androidx.compose.ui.unit.dp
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
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.design.setSpokenClock
import io.github.hussainhacko_svg.tonal.design.setStyledClock
import io.github.hussainhacko_svg.tonal.widgets.LocalizedWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.SystemLocale
import io.github.hussainhacko_svg.tonal.widgets.loadWidgetState
import java.util.Locale

internal val WIDE = 200.dp
private val TALL = 120.dp

class DigitalClockReceiver : LocalizedWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DigitalClock()
}

class DigitalClock : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = loadWidgetState(context, id)
        provideContent {
            val state = currentState<Preferences>().takeIf { it.asMap().isNotEmpty() } ?: initial
            DigitalClockContent(DigitalClockOptions.from(state), SystemLocale.current)
        }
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
            remoteViews = clockViews(context, options, locale, wide = size.width >= WIDE, tall = size.height >= TALL)
                .apply { setOnClickPendingIntent(R.id.clock_root, openClockApp) },
            modifier = GlanceModifier.fillMaxSize(),
        )
    }
}

/** The launcher formats the text, so [locale] must be the system language, not the app's. */
private fun clockViews(
    context: Context,
    options: DigitalClockOptions,
    locale: Locale,
    wide: Boolean,
    tall: Boolean,
): RemoteViews {
    val style = options.style
    val pattern12 = DateFormat.getBestDateTimePattern(locale, "hm")
    val pattern24 = DateFormat.getBestDateTimePattern(locale, "Hm")
    val isStacked = tall && !wide

    return RemoteViews(context.packageName, R.layout.digital_clock).apply {
        setStyledClock(
            context = context,
            slot = R.id.clock_time,
            style = style,
            color = style.shownText,
            format12 = when {
                isStacked -> stacked(pattern12)
                wide -> withSmallDayPeriod(pattern12)
                else -> withoutDayPeriod(pattern12)
            },
            format24 = if (isStacked) stacked(pattern24) else pattern24,
            lines = if (isStacked) 2 else 1,
        )
        val showDate = tall && options.showDate
        val spokenDate = if (showDate) ". " + DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM") else ""
        setSpokenClock(pattern12 + spokenDate, pattern24 + spokenDate)
        if (showDate) {
            val datePattern = DateFormat.getBestDateTimePattern(locale, dateFields(wide))
            setStyledClock(context, R.id.clock_date, style, style.shownAccent, datePattern, datePattern)
            setViewVisibility(R.id.clock_date, View.VISIBLE)
        } else {
            setViewVisibility(R.id.clock_date, View.GONE)
        }
    }
}

internal fun dateFields(wide: Boolean) = if (wide) "EEEEdMMMM" else "EEEdMMM"

private fun withSmallDayPeriod(pattern: String): CharSequence = SpannableString(pattern).apply {
    dayPeriodIndices(pattern).forEach {
        setSpan(RelativeSizeSpan(0.4f), it, it + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
}
