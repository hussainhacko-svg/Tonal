package io.github.hussainhacko_svg.tonal.design

import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.AndroidRemoteViews
import io.github.hussainhacko_svg.tonal.R

/** Text in the style's font that grows to fill [modifier]'s size. */
@Composable
fun StyledText(
    text: String,
    style: WidgetStyle,
    color: WidgetColor,
    modifier: GlanceModifier,
    alignment: WidgetAlignment = style.alignment,
    lines: Int = 1,
) {
    val context = LocalContext.current
    AndroidRemoteViews(styledText(context, style, color, text, alignment, lines), modifier)
}

@Composable
fun StyledIcon(@DrawableRes icon: Int, style: WidgetStyle, color: WidgetColor, modifier: GlanceModifier) {
    val views = RemoteViews(LocalContext.current.packageName, R.layout.styled_icon).apply {
        setImageViewResource(R.id.styled_icon, icon)
        color.applyTo(this, R.id.styled_icon, "setColorFilter", style.swapsInDark)
    }
    AndroidRemoteViews(views, modifier)
}
