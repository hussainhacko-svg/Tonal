package io.github.hussainhacko_svg.tonal.ui

import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidget
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClock
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidget
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastWidget
import kotlinx.coroutines.launch

private class GalleryEntry(
    val widget: GlanceAppWidget,
    val receiver: Class<out GlanceAppWidgetReceiver>,
    @param:StringRes val name: Int,
    @param:StringRes val description: Int,
    val previewSize: DpSize,
    val newWidget: (WidgetStyle) -> WidgetOptions<*>,
)

private val ENTRIES = listOf(
    GalleryEntry(
        widget = DigitalClock(),
        receiver = DigitalClockReceiver::class.java,
        name = R.string.digital_clock_name,
        description = R.string.digital_clock_description,
        previewSize = DpSize(260.dp, 130.dp),
        newWidget = { DigitalClockOptions(it) },
    ),
    GalleryEntry(
        widget = AnalogClock(),
        receiver = AnalogClockReceiver::class.java,
        name = R.string.analog_clock_name,
        description = R.string.analog_clock_description,
        previewSize = DpSize(150.dp, 150.dp),
        newWidget = { AnalogClockOptions(it) },
    ),
    GalleryEntry(
        widget = DateWidget(),
        receiver = DateWidgetReceiver::class.java,
        name = R.string.date_name,
        description = R.string.date_description,
        previewSize = DpSize(150.dp, 150.dp),
        newWidget = { DateWidgetOptions(it) },
    ),
    GalleryEntry(
        widget = BatteryWidget(),
        receiver = BatteryWidgetReceiver::class.java,
        name = R.string.battery_name,
        description = R.string.battery_description,
        previewSize = DpSize(150.dp, 150.dp),
        newWidget = { BatteryWidgetOptions(it) },
    ),
    GalleryEntry(
        widget = CurrentWeatherWidget(),
        receiver = CurrentWeatherReceiver::class.java,
        name = R.string.current_weather_name,
        description = R.string.current_weather_description,
        previewSize = DpSize(180.dp, 160.dp),
        newWidget = { CurrentWeatherOptions(it) },
    ),
    GalleryEntry(
        widget = ForecastWidget(),
        receiver = ForecastReceiver::class.java,
        name = R.string.forecast_name,
        description = R.string.forecast_description,
        previewSize = DpSize(300.dp, 300.dp),
        newWidget = { ForecastOptions(it) },
    ),
)

/** Home screen of the app. Lists the available widgets, in more columns on wider screens. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { context.startActivity(Intent(context, SettingsActivity::class.java)) }) {
                        Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings))
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(300.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("gallery"),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalItemSpacing = 16.dp,
        ) {
            items(ENTRIES, key = { it.name }) { WidgetCard(it) }
        }
    }
}

@Composable
private fun WidgetCard(entry: GalleryEntry) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Shows what a newly added widget will look like.
    val style by remember { DefaultStyle.flow(context) }.collectAsState(WidgetStyle())
    val state = remember(style) { entry.newWidget(style).toPreferences() }
    var unsupported by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WidgetPreview(
                widget = entry.widget,
                state = state,
                size = entry.previewSize,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp),
            )
            Text(stringResource(entry.name), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(entry.description), style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = {
                    scope.launch {
                        unsupported = !GlanceAppWidgetManager(context).requestPinGlanceAppWidget(entry.receiver)
                    }
                },
            ) {
                Text(stringResource(R.string.add_to_home_screen))
            }
            if (unsupported) {
                Text(stringResource(R.string.add_unsupported), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
