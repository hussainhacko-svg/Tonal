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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.lifecycle.lifecycleScope
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.loadWidgetState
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
            val saved = DigitalClockOptions.from(loadWidgetState(this@DigitalClockConfigActivity, glanceId))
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
    save = { options -> options.toPreferences().asMap().flatMap { (key, value) -> listOf(key.name, value) } },
    restore = { saved ->
        val preferences = mutablePreferencesOf()
        saved.chunked(2).forEach { (name, value) ->
            when (value) {
                is String -> preferences[stringPreferencesKey(name as String)] = value
                is Int -> preferences[intPreferencesKey(name as String)] = value
                is Boolean -> preferences[booleanPreferencesKey(name as String)] = value
            }
        }
        DigitalClockOptions.from(preferences)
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
                    size = DpSize(previewSize.width.coerceAtMost(300.dp), previewSize.height.coerceAtMost(180.dp)),
                )
            }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val setStyle = { style: WidgetStyle -> options = options.copy(style = style) }
                StyleOptions(options.style, setStyle)
                HorizontalDivider()
                Column(Modifier.padding(horizontal = 16.dp)) {
                    SwitchOption(R.string.option_show_date, options.showDate) { options = options.copy(showDate = it) }
                    StyleActions(options.style, setStyle)
                }
            }
        }
    }
}
