package io.github.hussainhacko_svg.tonal.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import java.text.NumberFormat

private val SHOWN = listOf(WidgetKind.DigitalClock, WidgetKind.Battery, WidgetKind.Date, WidgetKind.CurrentWeather)

/** The style that new widgets start with, shown on a few of them. */
@Composable
fun StyleScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val loaded by remember { DefaultStyle.flow(context) }.collectAsState(null)
    val style = loaded ?: return
    var library by rememberSaveable { mutableStateOf(false) }
    BackHandler(library) { library = false }
    if (library) {
        SavedStylesScreen(style, modifier) { library = false }
        return
    }
    TabScreen(R.string.my_style, modifier, action = {
        CollectionButton(R.string.saved_styles) { library = true }
    }) {
        PreviewCard(style, Modifier.fillMaxWidth()) {
            BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                val size = DpSize(((maxWidth - 10.dp) / 2).coerceAtMost(180.dp), 140.dp)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SHOWN.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { kind -> WidgetPreview(remember { kind.newWidget() }, remember(style) { kind.yours(style).toPreferences() }, size) }
                        }
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.settings_new_widgets_text),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Panel.STYLE.forEach { panel ->
            PanelRow(panel, style.summary(panel)) { context.startActivity(DefaultStyleActivity.intent(context, panel)) }
        }
    }
}

/** The main choices of one panel, in a few words. */
@Composable
private fun WidgetStyle.summary(panel: Panel): String = when (panel) {
    Panel.Text -> listOf(
        stringResource(font.label),
        NumberFormat.getPercentInstance(LocalLocale.current.platformLocale).format(textSize / 100.0),
    )
    Panel.Shape -> listOfNotNull(
        stringResource(corners.label),
        if (border == WidgetBorder.None) null else stringResource(R.string.option_border),
    )
    else -> listOfNotNull(
        stringResource(background.family.label),
        if (gradient == GradientDirection.None) null else stringResource(R.string.option_gradient),
    )
}.joinToString(" · ")

@Composable
private fun PanelRow(panel: Panel, summary: String, onClick: () -> Unit) {
    val (color, onColor) = panel.colors()
    Surface(onClick, Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp), color = color, contentColor = onColor) {
        Row(
            modifier = Modifier.heightIn(min = 80.dp).padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(panel.icon), null, Modifier.size(26.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(panel.label), style = MaterialTheme.typography.titleMedium)
                Text(summary, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(painterResource(R.drawable.ic_open), null)
        }
    }
}
