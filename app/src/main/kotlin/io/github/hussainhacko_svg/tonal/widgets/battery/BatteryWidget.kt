package io.github.hussainhacko_svg.tonal.widgets.battery

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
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
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import androidx.glance.layout.width
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.design.setStyledText
import io.github.hussainhacko_svg.tonal.widgets.AppLocale
import io.github.hussainhacko_svg.tonal.widgets.loadWidgetState
import java.text.NumberFormat
import java.util.Locale

/** The least height for a line of text. Arabic needs the most. */
private val MIN_LINE = 14.dp

/** The bar with the space around it. */
private val BAR = 18.dp

/** A smaller ring has no room for the percentage. */
private val MIN_RING = 48.dp

private val GAP = 8.dp

/** The least width for text beside the ring. */
private val MIN_SIDE = 40.dp

class BatteryWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = loadWidgetState(context, id)
        AppLocale.refresh(context)
        BatteryMonitor.refresh(context)
        provideContent {
            val state = currentState<Preferences>().takeIf { it.asMap().isNotEmpty() } ?: initial
            BatteryContent(BatteryWidgetOptions.from(state), BatteryMonitor.current, AppLocale.current)
        }
    }
}

@Composable
private fun BatteryContent(options: BatteryWidgetOptions, battery: Battery?, locale: Locale) {
    val context = LocalContext.current
    val style = options.style
    val openBatterySettings = PendingIntent.getActivity(
        context,
        0,
        Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    val percent = battery?.let { percentText(it.percent, locale) } ?: context.getString(R.string.battery_unknown_short)
    val status = context.getString(statusText(battery)).takeIf { options.showStatus || battery == null }

    WidgetSurface(style, openBatterySettings) { space ->
        val look = when {
            // Without a battery there is no level to draw, only the words that say so.
            battery == null -> BatteryLook.Number
            options.look == BatteryLook.Bar && space.height < MIN_LINE + BAR -> BatteryLook.Number
            options.look == BatteryLook.Ring && !space.isWide && min(space.width, space.height) < MIN_RING -> BatteryLook.Number
            else -> options.look
        }
        val textHeight = if (look == BatteryLook.Bar) space.height - BAR else space.height
        // The percentage is twice as high as the status.
        val sideStatus = status.takeIf { textHeight >= MIN_LINE * 3 }
        when {
            look != BatteryLook.Ring -> AndroidRemoteViews(
                remoteViews = lines(context, style, battery, percent, sideStatus, look == BatteryLook.Bar),
                modifier = GlanceModifier.fillMaxSize(),
            )
            space.isWide -> Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                AndroidRemoteViews(ring(context, style, battery!!, percent = null), GlanceModifier.size(space.height))
                Spacer(GlanceModifier.width(GAP))
                AndroidRemoteViews(
                    remoteViews = lines(context, style, battery, percent, sideStatus, hasBar = false, WidgetAlignment.Start),
                    modifier = GlanceModifier.width(space.width - space.height - GAP).height(space.height),
                )
            }
            else -> RingAboveStatus(context, style, battery!!, percent, status, space)
        }
    }
}

/** Whether text fits beside a ring that uses the full height. */
private val DpSize.isWide: Boolean get() = width >= height * 1.8f && width - height - GAP >= MIN_SIDE

@Composable
private fun RingAboveStatus(
    context: Context,
    style: WidgetStyle,
    battery: Battery,
    percent: String,
    status: String?,
    space: DpSize,
) {
    val statusHeight = if (status != null && space.height >= 90.dp) statusHeight(space) else 0.dp
    val position = when (style.alignment) {
        WidgetAlignment.Start -> Alignment.Start
        WidgetAlignment.Center -> Alignment.CenterHorizontally
        WidgetAlignment.End -> Alignment.End
    }
    Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = position) {
        AndroidRemoteViews(
            remoteViews = ring(context, style, battery, percent),
            modifier = GlanceModifier.size(min(space.width, space.height - statusHeight)),
        )
        if (statusHeight > 0.dp) {
            AndroidRemoteViews(
                remoteViews = lines(context, style, battery, percent = null, status, hasBar = false),
                modifier = GlanceModifier.fillMaxWidth().height(statusHeight),
            )
        }
    }
}

private fun statusHeight(space: DpSize): Dp = (space.height * 0.17f).let { if (it < MIN_LINE) MIN_LINE else it }

/** A ring with either the percentage or an icon in the middle. */
private fun ring(context: Context, style: WidgetStyle, battery: Battery, percent: String?) =
    RemoteViews(context.packageName, R.layout.battery_ring).apply {
        setProgress(style, battery)
        val isCharging = battery.state == PowerState.Charging
        // Next to the percentage only charging needs an icon; alone, the ring always has one.
        val icon = if (percent == null) R.id.battery_large_icon else R.id.battery_small_icon
        setViewVisibility(R.id.battery_small_icon, if (percent != null && isCharging) View.VISIBLE else View.GONE)
        setViewVisibility(R.id.battery_large_icon, if (percent == null) View.VISIBLE else View.GONE)
        setImageViewResource(icon, if (isCharging) R.drawable.ic_bolt else R.drawable.ic_battery)
        style.shownText.applyTo(this, icon, "setColorFilter", style.swapsInDark)
        setViewVisibility(R.id.battery_ring_middle, if (percent == null) View.GONE else View.VISIBLE)
        percent?.let { setStyledText(context, R.id.battery_ring_percent, style, style.shownText, it, WidgetAlignment.Center) }
    }

private fun lines(
    context: Context,
    style: WidgetStyle,
    battery: Battery?,
    percent: String?,
    status: String?,
    hasBar: Boolean,
    alignment: WidgetAlignment = style.alignment,
) = RemoteViews(context.packageName, R.layout.battery_lines).apply {
    setViewVisibility(R.id.battery_percent, if (percent == null) View.GONE else View.VISIBLE)
    percent?.let { setStyledText(context, R.id.battery_percent, style, style.shownText, it, alignment) }
    setViewVisibility(R.id.battery_status, if (status == null) View.GONE else View.VISIBLE)
    status?.let { setStyledText(context, R.id.battery_status, style, style.shownAccent, it, alignment) }
    setViewVisibility(R.id.battery_progress, if (hasBar) View.VISIBLE else View.GONE)
    if (hasBar && battery != null) setProgress(style, battery)
}

private fun RemoteViews.setProgress(style: WidgetStyle, battery: Battery) {
    setProgressBar(R.id.battery_progress, 100, battery.percent, false)
    style.shownAccent.applyTintTo(this, R.id.battery_progress, "setProgressTintList", style.swapsInDark)
    style.panel.applyTintTo(this, R.id.battery_progress, "setProgressBackgroundTintList", style.swapsInDark)
}

internal fun percentText(percent: Int, locale: Locale): String =
    NumberFormat.getPercentInstance(locale).format(percent / 100.0)

internal fun statusText(battery: Battery?): Int = when (battery?.state) {
    PowerState.OnBattery -> R.string.battery_name
    PowerState.PluggedIn -> R.string.battery_plugged_in
    PowerState.Charging -> R.string.battery_charging
    PowerState.Full -> R.string.battery_full
    null -> R.string.battery_unknown
}
