package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidget
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetReceiver
import kotlinx.coroutines.launch

/** Home screen of the app. Lists the available widgets. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            WidgetCard(
                widget = remember { DigitalClock() },
                receiver = DigitalClockReceiver::class.java,
                name = R.string.digital_clock_name,
                description = R.string.digital_clock_description,
                previewSize = DpSize(260.dp, 130.dp),
                newWidget = { DigitalClockOptions(it).toPreferences() },
            )
            WidgetCard(
                widget = remember { DateWidget() },
                receiver = DateWidgetReceiver::class.java,
                name = R.string.date_name,
                description = R.string.date_description,
                previewSize = DpSize(150.dp, 150.dp),
                newWidget = { DateWidgetOptions(it).toPreferences() },
            )
        }
    }
}

@Composable
private fun WidgetCard(
    widget: GlanceAppWidget,
    receiver: Class<out GlanceAppWidgetReceiver>,
    @StringRes name: Int,
    @StringRes description: Int,
    previewSize: DpSize,
    newWidget: (WidgetStyle) -> Preferences,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Shows what a newly added widget will look like.
    val style by remember { DefaultStyle.flow(context) }.collectAsState(WidgetStyle())
    val state = remember(style) { newWidget(style) }
    var unsupported by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WidgetPreview(
                widget = widget,
                state = state,
                size = previewSize,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp),
            )
            Text(stringResource(name), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(description), style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = {
                    scope.launch {
                        unsupported = !GlanceAppWidgetManager(context).requestPinGlanceAppWidget(receiver)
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
