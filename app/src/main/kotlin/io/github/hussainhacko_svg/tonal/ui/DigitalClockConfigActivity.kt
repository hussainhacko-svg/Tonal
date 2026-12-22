package io.github.hussainhacko_svg.tonal.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.lifecycle.lifecycleScope
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetPalette
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetTheme
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockReceiver
import kotlinx.coroutines.launch

/** Opened by the launcher to set up one placed digital clock. Nothing is stored until Save. */
class DigitalClockConfigActivity : ComponentActivity() {
    private val widget = DigitalClock()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        )
        val provider = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)?.provider
        if (provider != ComponentName(this, DigitalClockReceiver::class.java)) {
            finish()
            return
        }
        val manager = GlanceAppWidgetManager(this)
        val glanceId = manager.getGlanceIdBy(appWidgetId)

        lifecycleScope.launch {
            val size = manager.getAppWidgetSizes(glanceId).firstOrNull() ?: DpSize(180.dp, 180.dp)
            val saved = DigitalClockOptions.from(
                getAppWidgetState(this@DigitalClockConfigActivity, PreferencesGlanceStateDefinition, glanceId),
            )
            setContent {
                TonalTheme {
                    DigitalClockConfigScreen(
                        initial = saved,
                        previewSize = size,
                        widget = widget,
                        onCancel = ::finish,
                        onSave = { save(glanceId, appWidgetId, it) },
                    )
                }
            }
        }
    }

    private fun save(glanceId: GlanceId, appWidgetId: Int, options: DigitalClockOptions) {
        lifecycleScope.launch {
            updateAppWidgetState(this@DigitalClockConfigActivity, PreferencesGlanceStateDefinition, glanceId) {
                options.toPreferences()
            }
            widget.update(this@DigitalClockConfigActivity, glanceId)
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
            finish()
        }
    }
}

private val OptionsSaver = listSaver<DigitalClockOptions, Any>(
    save = { listOf(it.style.palette.name, it.style.theme.name, it.style.opacity, it.showDate) },
    restore = {
        DigitalClockOptions(
            style = WidgetStyle(
                palette = WidgetPalette.valueOf(it[0] as String),
                theme = WidgetTheme.valueOf(it[1] as String),
                requestedOpacity = it[2] as Int,
            ),
            showDate = it[3] as Boolean,
        )
    },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DigitalClockConfigScreen(
    initial: DigitalClockOptions,
    previewSize: DpSize,
    widget: DigitalClock,
    onCancel: () -> Unit,
    onSave: (DigitalClockOptions) -> Unit,
) {
    var options by rememberSaveable(stateSaver = OptionsSaver) { mutableStateOf(initial) }
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.digital_clock_name)) }) },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
                Button(onClick = { onSave(options) }) { Text(stringResource(R.string.save)) }
            }
        },
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            // The gradient makes background opacity visible.
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(
                        Brush.linearGradient(
                            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary),
                        ),
                    )
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                WidgetPreview(
                    widget = widget,
                    state = options.toPreferences(),
                    size = DpSize(previewSize.width.coerceAtMost(300.dp), previewSize.height.coerceAtMost(200.dp)),
                )
            }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StyleOptions(options.style) { options = options.copy(style = it) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .toggleable(options.showDate, role = Role.Switch) { options = options.copy(showDate = it) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.option_show_date),
                        modifier = Modifier.weight(1f).padding(end = 16.dp),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Switch(checked = options.showDate, onCheckedChange = null)
                }
            }
        }
    }
}
