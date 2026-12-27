package io.github.hussainhacko_svg.tonal.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.TonalWidget
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.loadWidgetState
import kotlinx.coroutines.launch

/** What the preview can show. Null is the size the widget has now. */
private enum class PreviewSize(@param:StringRes val label: Int, val size: DpSize?) {
    Own(R.string.preview_own, null),
    Small(R.string.preview_small, DpSize(64.dp, 90.dp)),
    Wide(R.string.preview_wide, DpSize(300.dp, 90.dp)),
    Large(R.string.preview_large, DpSize(300.dp, 180.dp)),
}

/** Opened by the launcher to set up one placed widget. Nothing is stored until Save. */
abstract class WidgetConfigActivity<T : WidgetOptions<T>>(
    private val widget: TonalWidget,
    private val receiver: Class<out GlanceAppWidgetReceiver>,
    @param:StringRes private val title: Int,
    private val readOptions: (Preferences) -> T,
) : ComponentActivity() {
    /** The panels with choices that only this kind of widget has. */
    protected open val ownPanels: List<Panel> = listOf(Panel.Look)

    /** The choices in one of [ownPanels]. */
    @Composable
    protected abstract fun OwnOptions(panel: Panel, options: T, onChange: (T) -> Unit)

    /** A drawing of the chosen look, if there are several. */
    @Composable
    protected open fun lookPicture(options: T): Painter? = null

    /** The place it shows, for a widget about a place. */
    protected open fun place(options: T): Place? = null

    /** Something that changes when the preview must be drawn again with the same options. */
    @Composable
    protected open fun previewKey(options: T): Any? = null

    /** Starts whatever the widget needs. Android may not have told the receiver about it yet. */
    protected open fun onSaved() = Unit

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        )
        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)
        if (info == null || info.provider != ComponentName(this, receiver)) {
            finish()
            return
        }
        val density = resources.displayMetrics.density
        val leastSize = DpSize((info.minResizeWidth / density).dp, (info.minResizeHeight / density).dp)
        val manager = GlanceAppWidgetManager(this)
        val glanceId = manager.getGlanceIdBy(appWidgetId)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) { widget.keepReady(applicationContext, glanceId) }
        }
        lifecycleScope.launch {
            val size = manager.getAppWidgetSizes(glanceId).firstOrNull() ?: DpSize(180.dp, 180.dp)
            val saved = readOptions(loadWidgetState(this@WidgetConfigActivity, glanceId))
            setContent {
                TonalTheme {
                    WidgetConfigScreen(
                        title = title,
                        initial = saved,
                        readOptions = readOptions,
                        previewSize = size,
                        leastSize = leastSize,
                        widget = widget,
                        onCancel = ::finish,
                        onSave = { save(glanceId, appWidgetId, it) },
                        previewKey = { previewKey(it) },
                        ownPanels = ownPanels,
                        ownOptions = { panel, options, onChange -> OwnOptions(panel, options, onChange) },
                        lookPicture = { lookPicture(it) },
                        place = ::place,
                        // Without a place there is nothing to show, so that comes first.
                        firstPanel = Panel.Place.takeIf { Panel.Place in ownPanels && place(saved) == null },
                    )
                }
            }
        }
    }

    private fun save(glanceId: GlanceId, appWidgetId: Int, options: T) {
        lifecycleScope.launch {
            // A widget opened from Tonal can be removed while its editor is in the background.
            if (AppWidgetManager.getInstance(this@WidgetConfigActivity).getAppWidgetInfo(appWidgetId)?.provider !=
                ComponentName(this@WidgetConfigActivity, receiver)
            ) {
                finish()
                return@launch
            }
            updateAppWidgetState(this@WidgetConfigActivity, PreferencesGlanceStateDefinition, glanceId) {
                options.toPreferences()
            }
            widget.update(this@WidgetConfigActivity, glanceId)
            onSaved()
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
            finish()
        }
    }
}

private fun <T : WidgetOptions<T>> optionsSaver(readOptions: (Preferences) -> T) = listSaver<T, Any>(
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
        readOptions(preferences)
    },
)

/**
 * First an overview with a tile for each panel. An open panel has the tiles above it as a row, and
 * the preview stays in view, so that every change can be seen.
 */
@Composable
internal fun <T : WidgetOptions<T>> WidgetConfigScreen(
    @StringRes title: Int,
    initial: T,
    readOptions: (Preferences) -> T,
    previewSize: DpSize,
    widget: TonalWidget,
    onCancel: () -> Unit,
    onSave: (T) -> Unit,
    /** The preview does not get smaller than the widget can. */
    leastSize: DpSize = DpSize.Zero,
    /** Whether this edits the style for new widgets. The screen it opens from is the overview then. */
    isDefaultStyle: Boolean = false,
    previewKey: @Composable (T) -> Any? = { null },
    ownPanels: List<Panel> = emptyList(),
    ownOptions: @Composable (Panel, T, (T) -> Unit) -> Unit = { _, _, _ -> },
    lookPicture: @Composable (T) -> Painter? = { null },
    place: (T) -> Place? = { null },
    firstPanel: Panel? = null,
) {
    var options by rememberSaveable(stateSaver = optionsSaver(readOptions)) { mutableStateOf(initial) }
    var shownSize by rememberSaveable { mutableStateOf(PreviewSize.Own) }
    var open by rememberSaveable { mutableStateOf(firstPanel) }
    var isLeaving by rememberSaveable { mutableStateOf(false) }
    val setStyle = { style: WidgetStyle -> options = options.withStyle(style) }
    val panels = ownPanels + Panel.STYLE
    val canGoToOverview = open != null && !isDefaultStyle
    val goBack = {
        when {
            canGoToOverview -> open = null
            options != initial -> isLeaving = true
            else -> onCancel()
        }
    }
    BackHandler(canGoToOverview || options != initial) { goBack() }

    val preview = @Composable { modifier: Modifier, most: DpSize ->
        PreviewCard(options.style, modifier) {
            // Keeps the options in place when the size changes.
            Box(Modifier.heightIn(min = most.height).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                val size = (shownSize.size ?: previewSize).let {
                    DpSize(it.width.coerceAtLeast(leastSize.width), it.height.coerceAtLeast(leastSize.height))
                }
                WidgetPreview(
                    widget = widget,
                    state = options.toPreferences(),
                    size = size,
                    key = previewKey(options),
                    // Shrinks the finished drawing, because a widget may look different at a smaller size.
                    scale = minOf(1f, most.width / size.width, most.height / size.height),
                )
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PreviewSize.entries.forEach { SizeChip(stringResource(it.label), it == shownSize, options.style) { shownSize = it } }
            }
        }
    }
    val overview = @Composable {
        PanelTiles(
            panels = panels,
            style = options.style,
            look = lookPicture(options),
            place = place(options).let { if (it == null) stringResource(R.string.place_none) else it.name ?: stringResource(R.string.my_location) },
        ) { open = it }
        OpacityOption(options.style, setStyle)
        StyleActions(options.style, setStyle)
    }
    val choices = @Composable { panel: Panel, modifier: Modifier ->
        Column(modifier) {
            PanelTabs(panels, panel, Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) { open = it }
            // Each panel starts at its top.
            key(panel) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = OPTION_MARGIN)
                        .padding(top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (panel) {
                        Panel.Color -> BackgroundOptions(options.style, setStyle)
                        Panel.Text -> TextOptions(options.style, setStyle)
                        Panel.Shape -> ShapeOptions(options.style, setStyle)
                        else -> ownOptions(panel, options) { options = it }
                    }
                    if (isDefaultStyle) StyleActions(options.style, setStyle, canReuse = false)
                }
            }
        }
    }
    val sides = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize().then(sides).imePadding()) {
            WidgetTopBar(stringResource(title), goBack) {
                Button({ onSave(options) }, Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.save)) }
            }
            BoxWithConstraints(Modifier.weight(1f)) {
                val panel = open
                if (isLow) {
                    Row {
                        Column(Modifier.width(332.dp).fillMaxHeight().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 12.dp, bottom = 12.dp)) {
                            preview(Modifier.fillMaxWidth(), DpSize(280.dp, 160.dp))
                        }
                        if (panel == null) {
                            Overview(Modifier.weight(1f), overview)
                        } else {
                            choices(panel, Modifier.weight(1f))
                        }
                    }
                } else if (panel == null) {
                    Overview(Modifier) {
                        preview(Modifier.fillMaxWidth(), DpSize(300.dp, 230.dp))
                        overview()
                    }
                } else {
                    // Leaves at least half of a small screen for the options.
                    val height = (this@BoxWithConstraints.maxHeight * 0.24f).coerceIn(110.dp, 180.dp)
                    Column {
                        // The keyboard needs the room when searching for a city.
                        if (WindowInsets.ime.getBottom(LocalDensity.current) == 0) {
                            preview(Modifier.fillMaxWidth().padding(horizontal = 12.dp), DpSize(300.dp, height))
                        }
                        choices(panel, Modifier.weight(1f))
                    }
                }
            }
        }
    }
    if (isLeaving) {
        AlertDialog(
            onDismissRequest = { isLeaving = false },
            title = { Text(stringResource(R.string.discard_title)) },
            confirmButton = { TextButton(onCancel) { Text(stringResource(R.string.discard)) } },
            dismissButton = { TextButton({ isLeaving = false }) { Text(stringResource(R.string.keep_editing)) } },
        )
    }
}

@Composable
private fun Overview(modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 12.dp).padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

/** In the colors of the area behind the preview, which can clash with those of the app. */
@Composable
private fun SizeChip(label: String, isSelected: Boolean, style: WidgetStyle, onClick: () -> Unit) {
    val onBackdrop = LocalContentColor.current
    Surface(
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier.heightIn(min = 40.dp).semantics { role = Role.RadioButton },
        shape = CircleShape,
        color = if (isSelected) onBackdrop else onBackdrop.copy(alpha = 0.1f),
        contentColor = if (isSelected) Color(backdropColor(style).toArgb(LocalContext.current)) else onBackdrop,
    ) {
        Box(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
