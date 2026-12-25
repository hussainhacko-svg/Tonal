package io.github.hussainhacko_svg.tonal.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    /** The choices that only this kind of widget has. */
    @Composable
    protected abstract fun OwnOptions(options: T, onChange: (T) -> Unit)

    /** The title of the tab with those choices. */
    @get:StringRes
    protected open val ownTab: Int = R.string.option_battery_look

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
                        ownTab = ownTab,
                        ownOptions = { options, onChange -> OwnOptions(options, onChange) },
                    )
                }
            }
        }
    }

    private fun save(glanceId: GlanceId, appWidgetId: Int, options: T) {
        lifecycleScope.launch {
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

private val STYLE_TABS = listOf(R.string.tab_background, R.string.tab_text, R.string.tab_shape)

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
    /** Whether this edits the style for new widgets, so that offering to save it as such makes no sense. */
    isDefaultStyle: Boolean = false,
    previewKey: @Composable (T) -> Any? = { null },
    /** The title for [ownOptions], if there are any. */
    @StringRes ownTab: Int? = null,
    ownOptions: @Composable (T, (T) -> Unit) -> Unit = { _, _ -> },
) {
    var options by rememberSaveable(stateSaver = optionsSaver(readOptions)) { mutableStateOf(initial) }
    var shownSize by rememberSaveable { mutableStateOf(PreviewSize.Own) }
    val setStyle = { style: WidgetStyle -> options = options.withStyle(style) }
    val tabs = listOfNotNull(ownTab) + STYLE_TABS
    var tab by rememberSaveable { mutableIntStateOf(0) }

    val header = @Composable { modifier: Modifier, showsPreview: Boolean ->
        PreviewBackdrop(options.style, onCancel, modifier, stringResource(title)) {
            if (!showsPreview) return@PreviewBackdrop
            // Keeps the options in place when the size changes.
            Box(Modifier.heightIn(min = 180.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                WidgetPreview(
                    widget = widget,
                    state = options.toPreferences(),
                    size = (shownSize.size ?: previewSize).let {
                        DpSize(it.width.coerceIn(leastSize.width, 300.dp), it.height.coerceIn(leastSize.height, 180.dp))
                    },
                    key = previewKey(options),
                )
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PreviewSize.entries.forEach { SizeChip(stringResource(it.label), it == shownSize, options.style) { shownSize = it } }
            }
        }
    }
    val choices = @Composable { modifier: Modifier ->
        Column(modifier) {
            PillTabs(tabs, tab, Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) { tab = it }
            // Each tab starts at its top.
            key(tab) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (tabs[tab]) {
                        R.string.tab_background -> BackgroundOptions(options.style, setStyle)
                        R.string.tab_text -> TextOptions(options.style, setStyle)
                        R.string.tab_shape -> ShapeOptions(options.style, setStyle)
                        else -> Column { ownOptions(options) { options = it } }
                    }
                    HorizontalDivider()
                    StyleActions(options.style, setStyle, canReuse = !isDefaultStyle)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(onCancel, Modifier.widthIn(min = 128.dp).heightIn(min = 56.dp)) { Text(stringResource(R.string.cancel)) }
                Button({ onSave(options) }, Modifier.weight(1f).heightIn(min = 56.dp)) { Text(stringResource(R.string.save)) }
            }
        }
    }
    Surface(color = MaterialTheme.colorScheme.surface) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)).imePadding()) {
            if (isLow) {
                Row {
                    header(Modifier.width(332.dp).fillMaxHeight().verticalScroll(rememberScrollState()), true)
                    choices(Modifier.weight(1f).statusBarsPadding())
                }
            } else {
                Column {
                    // The keyboard needs the room when searching for a city.
                    header(Modifier.fillMaxWidth(), WindowInsets.ime.getBottom(LocalDensity.current) == 0)
                    choices(Modifier.weight(1f))
                }
            }
        }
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

@Composable
private fun PillTabs(titles: List<Int>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), shape = CircleShape, color = colors.surfaceContainerHigh) {
        Row(Modifier.padding(4.dp).selectableGroup()) {
            titles.forEachIndexed { index, title ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (index == selected) colors.primary else Color.Transparent)
                        .selectable(index == selected, role = Role.Tab, onClick = { onSelect(index) })
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(title),
                        color = if (index == selected) colors.onPrimary else colors.onSurfaceVariant,
                        style = MaterialTheme.typography.titleSmall,
                        // Large text shrinks rather than breaking a word.
                        autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = MaterialTheme.typography.titleSmall.fontSize),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
