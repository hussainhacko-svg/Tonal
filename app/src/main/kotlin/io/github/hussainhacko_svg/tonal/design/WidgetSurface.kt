package io.github.hussainhacko_svg.tonal.design

import android.app.PendingIntent
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import io.github.hussainhacko_svg.tonal.R

/** Below this height, widgets need the space for content more than for padding. */
private val SHORT = 100.dp

/** The same for width. */
private val NARROW = 100.dp

/** Narrower than this, long Arabic dates do not fit even in tiny text. Less height still shrinks the text. */
private val MIN_TEXT_WIDTH = 72.dp

/** How far a corner of the content must stay inside a rounded corner, relative to its radius. */
private const val CORNER_INSET = 0.3f

/**
 * Draws everything in [style] that is not text, and places the content. Use it with
 * SizeMode.Exact, because text size and corner spacing depend on the real size.
 *
 * [onClick] covers the padding around the content. [content] receives the space it has.
 */
@Composable
fun WidgetSurface(style: WidgetStyle, onClick: PendingIntent, content: @Composable (DpSize) -> Unit) {
    val context = LocalContext.current
    val size = LocalSize.current
    val surface = RemoteViews(context.packageName, R.layout.widget_surface).apply {
        style.background.applyTo(this, R.id.surface_fill, "setColorFilter", style.swapsInDark)
        style.shownSecondColor.applyTo(this, R.id.surface_gradient, "setColorFilter", style.swapsInDark)
        setInt(R.id.surface_gradient, "setImageLevel", style.gradient.level)
        setFloat(R.id.surface_colors, "setAlpha", style.opacity / 100f)
        style.borderColor.applyTo(this, R.id.surface_border, "setColorFilter", style.swapsInDark)
        setInt(R.id.surface_border, "setImageLevel", style.borderLevel)
        setOnClickPendingIntent(R.id.widget_surface, onClick)
    }

    val resources = context.resources
    val radius = (resources.getDimension(style.corners.radius) / resources.displayMetrics.density).dp
    val inset = min(radius, min(size.width, size.height) / 2) * CORNER_INSET
    val horizontal = inset.coerceAtLeast(if (size.width < NARROW) 6.dp else 12.dp)
    val vertical = inset.coerceAtLeast(if (size.height < SHORT) 4.dp else 12.dp)
    // Text fills the space it gets, so smaller text means more padding.
    val fullWidth = size.width - horizontal * 2
    val spareWidth = fullWidth.unused(style.textSize).coerceAtMost((fullWidth - MIN_TEXT_WIDTH).coerceAtLeast(0.dp))
    val spareHeight = (size.height - vertical * 2).unused(style.textSize)
    val startShare = when (style.alignment) {
        WidgetAlignment.Start -> 0f
        WidgetAlignment.Center -> 0.5f
        WidgetAlignment.End -> 1f
    }

    Box(GlanceModifier.fillMaxSize().appWidgetBackground().cornerRadius(style.corners.radius)) {
        AndroidRemoteViews(surface, GlanceModifier.fillMaxSize())
        Box(
            modifier = GlanceModifier.fillMaxSize().padding(
                start = horizontal + spareWidth * startShare,
                top = vertical + spareHeight / 2,
                end = horizontal + spareWidth * (1 - startShare),
                bottom = vertical + spareHeight / 2,
            ),
        ) {
            content(DpSize(size.width - horizontal * 2 - spareWidth, size.height - vertical * 2 - spareHeight))
        }
    }
}

private fun Dp.unused(percentUsed: Int): Dp = (this * (1 - percentUsed / 100f)).coerceAtLeast(0.dp).coerceAtMost(this)
