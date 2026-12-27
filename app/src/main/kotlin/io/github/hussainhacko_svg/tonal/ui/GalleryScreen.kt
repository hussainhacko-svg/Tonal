package io.github.hussainhacko_svg.tonal.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R

private val GAP = 8.dp
private val ROW_GAP = 18.dp
private val NAME_GAP = 7.dp

/** Every widget, laid out like a home screen. Two halves side by side on wider screens. */
@Composable
fun GalleryScreen(modifier: Modifier = Modifier) {
    var managing by rememberSaveable { mutableStateOf(false) }
    BackHandler(managing) { managing = false }
    if (managing) {
        MyWidgets(modifier) { managing = false }
        return
    }
    TabScreen(R.string.app_name, modifier, action = {
        CollectionButton(R.string.my_widgets) { managing = true }
    }) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 600.dp) {
                val half = (maxWidth - 24.dp) / 2
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    SmallWidgets(half)
                    WideWidgets(half)
                }
            } else {
                val width = maxWidth
                Column(verticalArrangement = Arrangement.spacedBy(ROW_GAP)) {
                    SmallWidgets(width)
                    WideWidgets(width)
                }
            }
        }
    }
}

@Composable
private fun SmallWidgets(width: Dp) {
    val side = (width - GAP) / 3
    val height = side.coerceAtMost(150.dp) * 0.94f
    // The large tile is as tall as the two beside it, with the name between them.
    val name = with(LocalDensity.current) { MaterialTheme.typography.labelLarge.lineHeight.toDp() } + NAME_GAP
    Column(Modifier.width(width), verticalArrangement = Arrangement.spacedBy(ROW_GAP)) {
        Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
            Tile(WidgetKind.DigitalClock, DpSize(width - side - GAP, height * 2 + ROW_GAP + name))
            Column(verticalArrangement = Arrangement.spacedBy(ROW_GAP)) {
                Tile(WidgetKind.Battery, DpSize(side, height))
                Tile(WidgetKind.Date, DpSize(side, height))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
            val clock = (width * 0.41f).coerceAtMost(180.dp)
            Tile(WidgetKind.AnalogClock, DpSize(clock, clock))
            Tile(WidgetKind.CurrentWeather, DpSize(width - clock - GAP, clock))
        }
    }
}

@Composable
private fun WideWidgets(width: Dp) {
    Column(Modifier.width(width), verticalArrangement = Arrangement.spacedBy(ROW_GAP)) {
        Tile(WidgetKind.Calendar, DpSize(width, 224.dp))
        Tile(WidgetKind.Forecast, DpSize(width, 170.dp))
    }
}

@Composable
private fun Tile(kind: WidgetKind, size: DpSize) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .width(size.width)
            .clip(RoundedCornerShape(28.dp))
            .clickable { context.startActivity(WidgetPageActivity.intent(context, kind)) },
        verticalArrangement = Arrangement.spacedBy(NAME_GAP),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WidgetPreview(remember { kind.newWidget() }, remember { kind.cover().toPreferences() }, size)
        Text(stringResource(kind.title), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}
