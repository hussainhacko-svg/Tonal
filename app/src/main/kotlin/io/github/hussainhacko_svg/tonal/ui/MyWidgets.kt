package io.github.hussainhacko_svg.tonal.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.orStyle
import io.github.hussainhacko_svg.tonal.widgets.weather.readPlace
import java.io.IOException
import java.text.NumberFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private class PlacedWidget(
    val id: Int,
    val kind: WidgetKind,
    val number: Int?,
    val state: Preferences,
    val size: DpSize,
)

/** Ask Android each time. The launcher can add, resize or remove copies while Tonal is away. */
private suspend fun placedWidgets(context: Context): List<PlacedWidget> = withContext(Dispatchers.IO) {
    val system = AppWidgetManager.getInstance(context)
    val glance = GlanceAppWidgetManager(context)
    val default = DefaultStyle.flow(context).first()
    WidgetKind.entries.flatMap { kind ->
        val provider = ComponentName(context, kind.receiver)
        val ids = system.getAppWidgetIds(provider).sorted()
        ids.mapIndexedNotNull { index, id ->
            val glanceId = try {
                glance.getGlanceIdBy(id)
            } catch (_: IllegalArgumentException) {
                return@mapIndexedNotNull null
            }
            // A read here must never initialize or overwrite a pending placement.
            val state = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId).orStyle(default)
            val size = glance.getAppWidgetSizes(glanceId).firstOrNull { it.width > 0.dp && it.height > 0.dp }
            if (system.getAppWidgetInfo(id)?.provider != provider) return@mapIndexedNotNull null
            PlacedWidget(id, kind, (index + 1).takeIf { ids.size > 1 }, state, size ?: kind.placedSize)
        }
    }
}

@Composable
internal fun MyWidgets(modifier: Modifier, onBack: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var widgets by remember { mutableStateOf<List<PlacedWidget>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var reload by remember { mutableStateOf(false) }
    LaunchedEffect(owner, reload) {
        owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            failed = false
            try {
                widgets = placedWidgets(context)
            } catch (_: IOException) {
                failed = true
            }
        }
    }
    Column(modifier) {
        WidgetTopBar(stringResource(R.string.my_widgets), onBack)
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val copies = widgets
            when {
                failed -> item { TextButton({ reload = !reload }) { Text(stringResource(R.string.load_retry)) } }
                copies == null -> item { Text(stringResource(R.string.loading)) }
                copies.isEmpty() -> item {
                    Surface(shape = RoundedCornerShape(32.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(stringResource(R.string.no_widgets), style = MaterialTheme.typography.titleMedium)
                            Button(onBack, Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.browse_widgets)) }
                        }
                    }
                }
                else -> items(copies, key = { it.id }) { copy ->
                    PlacedCard(copy) {
                        val info = AppWidgetManager.getInstance(context).getAppWidgetInfo(copy.id)
                        val component = info?.configure
                        if (component != null && info.provider == ComponentName(context, copy.kind.receiver)) {
                            context.startActivity(Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                                .setComponent(component).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, copy.id))
                        } else reload = !reload
                    }
                }
            }
        }
    }
}

@Composable
private fun PlacedCard(copy: PlacedWidget, edit: () -> Unit) {
    val style = WidgetStyle.from(copy.state)
    val title = stringResource(copy.kind.title)
    val label = copy.number?.let {
        stringResource(R.string.widget_copy, title, NumberFormat.getIntegerInstance(LocalLocale.current.platformLocale).format(it))
    } ?: title
    Surface(onClick = edit, shape = RoundedCornerShape(36.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(8.dp)) {
            PreviewCard(style, Modifier.fillMaxWidth()) {
                val weather = copy.kind == WidgetKind.CurrentWeather || copy.kind == WidgetKind.Forecast
                if (weather && readPlace(copy.state) == null) {
                    Text(stringResource(R.string.weather_no_place), Modifier.padding(16.dp))
                } else {
                    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        val scale = minOf(1f, maxWidth / copy.size.width, 184.dp / copy.size.height)
                        // A new snapshot refreshes battery and weather even when options are unchanged.
                        WidgetPreview(remember(copy.kind) { copy.kind.newWidget() }, copy.state, copy.size, key = copy, scale = scale)
                    }
                }
            }
            FlowRow(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                FlowRow {
                    CopyStyleButton(style)
                    CollectionButton(R.string.edit_widget, edit)
                }
            }
        }
    }
}
