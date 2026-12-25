package io.github.hussainhacko_svg.tonal.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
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

/** Stays behind the status bar when the backdrop scrolls away, so that nothing shows through it. */
@Composable
fun StatusBarBackdrop(style: WidgetStyle) {
    val color = Color(backdropColor(style).toArgb(LocalContext.current))
    Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(color))
}

/** The colored top of a screen that is about one widget. The text and buttons in it are readable on it. */
@Composable
fun PreviewBackdrop(
    style: WidgetStyle,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val context = LocalContext.current
    val color = backdropColor(style)
    val onColor = Color(color.withGrade(if (color.isLight) 10 else 95).toArgb(context))
    val window = LocalActivity.current?.window
    val view = LocalView.current
    if (window != null) SideEffect { WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = color.isLight }
    Column(
        modifier = modifier
            .background(Color(color.toArgb(context)), RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
            .statusBarsPadding()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalContentColor provides onColor) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                }
                if (title != null) {
                    Text(title, Modifier.padding(horizontal = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                }
            }
            content()
        }
    }
}
