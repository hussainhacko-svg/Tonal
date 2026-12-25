package io.github.hussainhacko_svg.tonal.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import kotlin.math.abs

/**
 * The grade of the widget's own color to show behind it: close to it, but different enough to see
 * the edge. Behind a clear widget it is dark enough for the light text of such a widget.
 */
internal fun WidgetStyle.backdropGrade(isDark: Boolean): Int {
    if (dependsOnWallpaper && opacity < 50) return if (shownText.isLight) 30 else 90
    val shown = if (isDark && swapsInDark) WidgetColor.darkGrade(background.grade) else background.grade
    val grades = if (isDark) listOf(30, 10) else listOf(80, 95)
    return grades.firstOrNull { abs(it - shown) >= 10 } ?: grades.last()
}

/** Such as a phone on its side, which has no room for a preview above everything else. */
internal val BoxWithConstraintsScope.isLow: Boolean get() = maxWidth > maxHeight && maxWidth >= 600.dp

@Composable
internal fun backdropColor(style: WidgetStyle): WidgetColor = style.background.withGrade(style.backdropGrade(isSystemInDarkTheme()))

/** A color of this widget as it looks now, which may be darker in dark mode. */
@Composable
internal fun WidgetStyle.shown(color: WidgetColor): Color {
    val swaps = isSystemInDarkTheme() && swapsInDark
    return Color((if (swaps) color.withGrade(WidgetColor.darkGrade(color.grade)) else color).toArgb(LocalContext.current))
}

/** The colored area behind a widget. The text and buttons in it are readable on it. */
@Composable
fun PreviewCard(style: WidgetStyle, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val context = LocalContext.current
    val color = backdropColor(style)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(40.dp),
        color = Color(color.toArgb(context)),
        contentColor = Color(color.withGrade(if (color.isLight) 10 else 95).toArgb(context)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

/** The top of a screen about one widget. */
@Composable
fun WidgetTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 4.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
        }
        Text(title, Modifier.weight(1f).padding(horizontal = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        action()
    }
}
