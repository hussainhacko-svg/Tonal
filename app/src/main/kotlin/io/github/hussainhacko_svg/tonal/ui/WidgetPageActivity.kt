package io.github.hussainhacko_svg.tonal.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import kotlinx.coroutines.launch

private const val KIND = "kind"
private const val COPIED = "copied"

/** One widget with its ready-made styles, to add it to the home screen. */
class WidgetPageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val kind = WidgetKind.entries.find { it.name == intent.getStringExtra(KIND) }
        if (kind == null) {
            finish()
            return
        }
        setContent {
            TonalTheme {
                WidgetPage(kind, onBack = ::finish)
            }
        }
    }

    companion object {
        fun intent(context: Context, kind: WidgetKind): Intent = Intent(context, WidgetPageActivity::class.java).putExtra(KIND, kind.name)
    }
}

/** About the size of a newly placed widget, so that the pictures here look like the result. */
internal val WidgetKind.placedSize: DpSize
    get() = when (this) {
        WidgetKind.Calendar -> DpSize(300.dp, 250.dp)
        WidgetKind.Forecast -> DpSize(300.dp, 190.dp)
        else -> DpSize(170.dp, 200.dp)
    }

@Composable
private fun WidgetPage(kind: WidgetKind, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val loaded by remember { DefaultStyle.flow(context) }.collectAsState(null)
    val style = loaded ?: return
    val presets = remember(style) { kind.presets(style) }
    val widget = remember { kind.newWidget() }
    var chosen by rememberSaveable { mutableIntStateOf(0) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    var savedId by rememberSaveable { mutableStateOf<String?>(null) }
    val library = rememberLibrary()
    if (savedId != null && library == null) return
    val saved = library?.entries?.find { it.id == savedId }
    if (choosing) StylePicker(library, { choosing = false }) {
        savedId = it.id
        choosing = false
    }
    var unsupported by remember { mutableStateOf(false) }
    val customStyle = if (savedId == COPIED) library?.copied else saved?.style
    val options = remember(customStyle, presets, chosen) {
        val base = presets[chosen].options
        if (customStyle == null) base else base.withStyle(customStyle)
    }

    val header = @Composable { modifier: Modifier ->
        PreviewCard(options.style, modifier) {
            WidgetPreview(widget, remember(options) { options.toPreferences() }, kind.placedSize, Modifier.padding(vertical = 20.dp))
        }
    }
    val details = @Composable { modifier: Modifier ->
        Column(modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(kind.description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(if (kind == WidgetKind.Forecast) R.string.sizes_from_2x2 else R.string.sizes_from_1x1),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.ready_styles),
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (library != null && library.entries.isNotEmpty()) {
                    CollectionButton(R.string.saved_styles) { choosing = true }
                }
                if (library?.copied != null) {
                    CollectionButton(R.string.paste_style) { savedId = COPIED }
                }
            }
            if (customStyle != null) {
                Text(saved?.name ?: stringResource(R.string.copied_style), style = MaterialTheme.typography.titleMedium)
            }
            PresetGrid(kind, presets, if (customStyle == null) chosen else -1) {
                savedId = null
                chosen = it
            }
        }
    }
    val add = @Composable {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (unsupported) Text(stringResource(R.string.add_unsupported), style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = { scope.launch { unsupported = !requestPin(context, kind, options, kind.placedSize) } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            ) {
                Text(stringResource(R.string.add_to_home_screen), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))) {
            WidgetTopBar(stringResource(kind.title), onBack)
            BoxWithConstraints(Modifier.weight(1f)) {
                if (isLow) {
                    Row {
                        Column(Modifier.width(332.dp).fillMaxHeight().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 12.dp, bottom = 12.dp)) {
                            header(Modifier.fillMaxWidth())
                        }
                        Column(Modifier.weight(1f)) {
                            details(Modifier.weight(1f).verticalScroll(rememberScrollState()))
                            add()
                        }
                    }
                } else {
                    Column {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            header(Modifier.fillMaxWidth().padding(horizontal = 12.dp))
                            details(Modifier)
                        }
                        add()
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetGrid(kind: WidgetKind, presets: List<WidgetPreset>, chosen: Int, onChoose: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Large text and wide widgets need wider columns.
        val columns = (maxWidth / ((if (kind.isWide) 150.dp else 84.dp) * LocalDensity.current.fontScale)).toInt().coerceIn(2, presets.size)
        val width = maxWidth / columns
        Column(Modifier.selectableGroup()) {
            presets.withIndex().chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { (index, preset) ->
                        Preset(kind, preset, index == chosen, width, Modifier.weight(1f)) { onChoose(index) }
                    }
                    if (row.size < columns) Spacer(Modifier.weight((columns - row.size).toFloat()))
                }
            }
        }
    }
}

@Composable
private fun Preset(kind: WidgetKind, preset: WidgetPreset, isChosen: Boolean, width: Dp, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ring = RoundedCornerShape(27.dp)
    Column(
        modifier = modifier.clip(ring).selectable(isChosen, role = Role.RadioButton, onClick = onClick).padding(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // The thin line sets the lightest and darkest styles apart from the screen.
        Box(Modifier.border(if (isChosen) 3.dp else 1.dp, if (isChosen) colors.primary else colors.outlineVariant, ring).padding(6.dp)) {
            WidgetPreview(
                widget = remember { kind.newWidget() },
                state = remember(preset) { preset.options.toPreferences() },
                size = kind.placedSize,
                scale = ((width - 20.dp) / kind.placedSize.width).coerceAtMost(0.8f),
            )
        }
        Text(stringResource(preset.name), Modifier.padding(bottom = 6.dp), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}
