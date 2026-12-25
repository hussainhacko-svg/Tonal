package io.github.hussainhacko_svg.tonal.widgets.clock

import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.format.DateFormat
import android.text.style.RelativeSizeSpan
import android.view.View
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.core.text.layoutDirection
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
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.design.setStyledClock
import io.github.hussainhacko_svg.tonal.widgets.LocalizedWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.SystemLocale
import io.github.hussainhacko_svg.tonal.widgets.loadWidgetState
import java.util.Locale

internal val WIDE = 200.dp
private val TALL = 120.dp

/** Narrower than this did not exist before 1x1 was possible. */
private val NARROW = 100.dp

/** With less height, one line is easier to read than two. */
private val MIN_STACK = 40.dp

/** The least room for hours and minutes next to each other, and for one above the other. */
private val MIN_ROW = DpSize(72.dp, 28.dp)
private val MIN_COLUMN = DpSize(40.dp, 60.dp)

private val MIN_DATE_WIDTH = 72.dp
private val DATE_HEIGHT = 24.dp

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
    val openClockApp = openClockApp(context)
    WidgetSurface(options.style, openClockApp) { space ->
        AndroidRemoteViews(
            remoteViews = clockViews(context, options, locale, size, space)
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
    size: DpSize,
    space: DpSize,
): RemoteViews {
    val style = options.style
    val wide = size.width >= WIDE
    val tall = size.height >= TALL
    val pattern12 = DateFormat.getBestDateTimePattern(locale, "hm")
    val pattern24 = DateFormat.getBestDateTimePattern(locale, "Hm")
    val hasDate = tall && options.showDate && space.width >= MIN_DATE_WIDTH
    // One column is too narrow for a readable time on one line.
    val isNarrow = size.width < NARROW && size.height >= size.width * 0.9f
    val isStacked = space.height >= MIN_STACK &&
        (options.look == DigitalLook.Stacked || options.look == DigitalLook.Standard && (tall && !wide || isNarrow))
    val timeHeight = space.height - if (hasDate) DATE_HEIGHT else 0.dp
    val isRow = space.width >= timeHeight * 1.1f
    val least = if (isRow) MIN_ROW else MIN_COLUMN
    val hasParts = space.width >= least.width && space.height >= least.height &&
        (options.look == DigitalLook.LargeHours || options.look == DigitalLook.Tiles)

    return RemoteViews(context.packageName, R.layout.digital_clock).apply {
        if (hasParts) {
            val parts = clockParts(context, options, hourOnly(pattern12), hourOnly(pattern24), isRow)
            if (isRow && options.look == DigitalLook.LargeHours) {
                // The two meet inside a box, and the free space beside it decides the position.
                val free = ((space.width - timeHeight * 1.9f).coerceAtLeast(0.dp).value * context.resources.displayMetrics.density).toInt()
                val isMirrored = locale.layoutDirection == View.LAYOUT_DIRECTION_RTL
                val left = when (style.alignment) {
                    WidgetAlignment.Start -> if (isMirrored) free else 0
                    WidgetAlignment.Center -> free / 2
                    WidgetAlignment.End -> if (isMirrored) 0 else free
                }
                parts.setViewPadding(R.id.clock_parts, left, 0, free - left, 0)
            }
            removeAllViews(R.id.clock_time)
            addView(R.id.clock_time, parts)
        } else {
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
        }
        if (hasDate) {
            val datePattern = DateFormat.getBestDateTimePattern(locale, dateFields(wide))
            setStyledClock(context, R.id.clock_date, style, style.shownAccent, datePattern, datePattern)
            setViewVisibility(R.id.clock_date, View.VISIBLE)
        } else {
            setViewVisibility(R.id.clock_date, View.GONE)
        }
    }
}

/** Hours and minutes as separate clocks, next to each other or one above the other. */
private fun clockParts(context: Context, options: DigitalClockOptions, hour12: String, hour24: String, isRow: Boolean): RemoteViews {
    val style = options.style
    val isTiles = options.look == DigitalLook.Tiles
    val layout = when {
        isTiles && isRow -> R.layout.clock_tiles_row
        isTiles -> R.layout.clock_tiles_column
        isRow -> R.layout.clock_hours_row
        else -> R.layout.clock_hours_column
    }
    return RemoteViews(context.packageName, layout).apply {
        if (isTiles) {
            style.panel.applyTo(this, R.id.clock_hour_tile, "setColorFilter", style.swapsInDark)
            style.panel.applyTo(this, R.id.clock_minute_tile, "setColorFilter", style.swapsInDark)
        }
        // Next to each other, large hours and small minutes meet in the middle.
        val hourAlignment = if (isTiles) WidgetAlignment.Center else if (isRow) WidgetAlignment.End else style.alignment
        val minuteAlignment = if (isTiles) WidgetAlignment.Center else if (isRow) WidgetAlignment.Start else style.alignment
        setStyledClock(context, R.id.clock_hour, style, style.shownText, hour12, hour24, alignment = hourAlignment)
        setStyledClock(context, R.id.clock_minute, style, style.shownAccent, "mm", "mm", alignment = minuteAlignment)
    }
}

internal fun dateFields(wide: Boolean) = if (wide) "EEEEdMMMM" else "EEEdMMM"

private fun withSmallDayPeriod(pattern: String): CharSequence = SpannableString(pattern).apply {
    dayPeriodIndices(pattern).forEach {
        setSpan(RelativeSizeSpan(0.4f), it, it + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
}
