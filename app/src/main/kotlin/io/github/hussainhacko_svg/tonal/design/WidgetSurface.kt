package io.github.hussainhacko_svg.tonal.design

import android.app.PendingIntent
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import io.github.hussainhacko_svg.tonal.R

/** Below this height, widgets need the space for content more than for padding. */
private val SHORT = 100.dp

/** Background shared by rectangular widgets. [onClick] covers the padding around the content. */
@Composable
fun WidgetSurface(
    style: WidgetStyle,
    onClick: PendingIntent,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(android.R.dimen.system_app_widget_background_radius),
    ) {
        // Not a Glance background: this way the launcher looks up the color itself,
        // and opacity can still be applied to it.
        val surface = RemoteViews(LocalContext.current.packageName, R.layout.widget_surface).apply {
            setColor(R.id.widget_surface, "setColorFilter", style.palette.colors(style.theme).container)
            setInt(R.id.widget_surface, "setImageAlpha", style.opacity * 255 / 100)
            setOnClickPendingIntent(R.id.widget_surface, onClick)
        }
        AndroidRemoteViews(surface, GlanceModifier.fillMaxSize())
        Box(
            modifier = GlanceModifier.fillMaxSize().padding(
                horizontal = R.dimen.widget_padding,
                vertical = if (LocalSize.current.height < SHORT) R.dimen.widget_padding_short else R.dimen.widget_padding,
            ),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
