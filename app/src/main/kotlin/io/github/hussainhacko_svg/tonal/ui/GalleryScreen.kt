package io.github.hussainhacko_svg.tonal.ui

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
import androidx.glance.appwidget.GlanceAppWidgetManager
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockReceiver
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
            DigitalClockCard()
        }
    }
}

@Composable
private fun DigitalClockCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val widget = remember { DigitalClock() }
    // Shows what a newly added widget will look like.
    val style by remember { DefaultStyle.flow(context) }.collectAsState(WidgetStyle())
    val state = remember(style) { DigitalClockOptions(style).toPreferences() }
    var unsupported by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WidgetPreview(
                widget = widget,
                state = state,
                size = DpSize(260.dp, 130.dp),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp),
            )
            Text(stringResource(R.string.digital_clock_name), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.digital_clock_description), style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = {
                    scope.launch {
                        unsupported = !GlanceAppWidgetManager(context)
                            .requestPinGlanceAppWidget(DigitalClockReceiver::class.java)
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
