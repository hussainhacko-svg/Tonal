package io.github.hussainhacko_svg.tonal.widgets.clock

import android.content.Context
import android.graphics.drawable.Icon
import android.view.View
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.size
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.design.setStyledText
import io.github.hussainhacko_svg.tonal.widgets.LocalizedWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.SystemLocale
import io.github.hussainhacko_svg.tonal.widgets.loadWidgetState
import java.text.NumberFormat
import java.util.Locale

/** On a smaller dial, numbers would be cut off, so dots replace them. Arabic digits need the most height. */
internal val MIN_DIAL_FOR_NUMBERS = 84.dp

class AnalogClockReceiver : LocalizedWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AnalogClock()
}

class AnalogClock : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = loadWidgetState(context, id)
        provideContent {
            val state = currentState<Preferences>().takeIf { it.asMap().isNotEmpty() } ?: initial
            AnalogClockContent(AnalogClockOptions.from(state), SystemLocale.current)
        }
    }
}

@Composable
private fun AnalogClockContent(options: AnalogClockOptions, locale: Locale) {
    val context = LocalContext.current
    val openClockApp = openClockApp(context)
    WidgetSurface(options.style, openClockApp) { space ->
        val position = when (options.style.alignment) {
            WidgetAlignment.Start -> Alignment.CenterStart
            WidgetAlignment.Center -> Alignment.Center
            WidgetAlignment.End -> Alignment.CenterEnd
        }
        val dial = min(space.width, space.height)
        Box(GlanceModifier.fillMaxSize(), contentAlignment = position) {
            AndroidRemoteViews(
                remoteViews = analogViews(context, options, locale, dial)
                    .apply { setOnClickPendingIntent(R.id.analog_root, openClockApp) },
                modifier = GlanceModifier.size(dial),
            )
        }
    }
}

private val NUMBER_SLOTS = mapOf(12 to R.id.analog_12, 3 to R.id.analog_3, 6 to R.id.analog_6, 9 to R.id.analog_9)

private fun analogViews(context: Context, options: AnalogClockOptions, locale: Locale, dial: Dp): RemoteViews {
    val style = options.style
    val markers = when (options.markers) {
        ClockMarkers.Numbers if dial < MIN_DIAL_FOR_NUMBERS -> ClockMarkers.Dots
        // Sixty marks would run into each other.
        ClockMarkers.Minutes if dial < MIN_DIAL_FOR_NUMBERS -> ClockMarkers.Lines
        else -> options.markers
    }
    val hands = RemoteViews(context.packageName, R.layout.analog_hands).apply {
        fun setPart(name: String, drawing: Int) = setIcon(R.id.analog_clock, "set$name", Icon.createWithResource(context, drawing))
        setPart("Dial", markers.dial)
        setPart("HourHand", options.hands.hour)
        setPart("MinuteHand", options.hands.minute)
        style.shownAccent.applyTintTo(this, R.id.analog_clock, "setDialTintList", style.swapsInDark)
        style.shownText.applyTintTo(this, R.id.analog_clock, "setHourHandTintList", style.swapsInDark)
        style.shownText.applyTintTo(this, R.id.analog_clock, "setMinuteHandTintList", style.swapsInDark)
        if (options.showSeconds) {
            setPart("SecondHand", R.drawable.clock_hand_second)
            style.shownAccent.applyTintTo(this, R.id.analog_clock, "setSecondHandTintList", style.swapsInDark)
        }
    }
    return RemoteViews(context.packageName, R.layout.analog_clock).apply {
        setViewVisibility(R.id.analog_face, if (options.face.drawing == null) View.GONE else View.VISIBLE)
        options.face.drawing?.let { setImageViewResource(R.id.analog_face, it) }
        style.panel.applyTo(this, R.id.analog_face, "setColorFilter", style.swapsInDark)

        val hasNumbers = markers == ClockMarkers.Numbers
        setViewVisibility(R.id.analog_numbers, if (hasNumbers) View.VISIBLE else View.GONE)
        if (hasNumbers) {
            val format = NumberFormat.getIntegerInstance(locale)
            NUMBER_SLOTS.forEach { (hour, slot) ->
                setStyledText(context, slot, style, style.shownAccent, format.format(hour), WidgetAlignment.Center)
            }
        }
        // A fresh view each time, because a second hand cannot be removed from an existing one.
        removeAllViews(R.id.analog_hands)
        addView(R.id.analog_hands, hands)
    }
}
