package io.github.hussainhacko_svg.tonal.ui

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.WidgetStyle

/** Shown large at the top instead of in the list. */
private val FEATURED = WidgetKind.AnalogClock

private val CLOCK_SIZE = 264.dp

/** Home screen of the app: a featured widget, then all of them, in more columns on wider screens. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val style by remember { DefaultStyle.flow(context) }.collectAsState(WidgetStyle())
    var category by rememberSaveable { mutableStateOf<WidgetCategory?>(null) }
    val open = { kind: WidgetKind -> context.startActivity(WidgetPageActivity.intent(context, kind)) }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = { context.startActivity(Intent(context, SettingsActivity::class.java)) }) {
                        Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings))
                    }
                },
            )
        },
    ) { innerPadding ->
        val kinds = WidgetKind.entries.filter { if (category == null) it != FEATURED else it.category == category }
        // Large text needs wider columns.
        val column = 150.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.15f)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(column),
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("gallery"),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (category == null) item(key = FEATURED, span = { GridItemSpan(maxLineSpan) }) { Featured { open(FEATURED) } }
            item(key = "categories", span = { GridItemSpan(maxLineSpan) }) { Categories(category) { category = it } }
            items(
                items = kinds,
                key = { it },
                span = { GridItemSpan(if (it.isWide) 2.coerceAtMost(maxLineSpan) else 1) },
            ) { WidgetCard(it, style) { open(it) } }
        }
    }
}

/** A clock larger than its card. The light and dark themes use different roles, to stay strong in both. */
@Composable
private fun Featured(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val words = 124.dp * LocalDensity.current.fontScale
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(40.dp),
        color = if (isDark) colors.primaryContainer else colors.primary,
        contentColor = if (isDark) colors.onPrimaryContainer else colors.onPrimary,
    ) {
        Box(Modifier.heightIn(min = 252.dp)) {
            // Takes its size from the words, so that large text makes the card grow.
            BoxWithConstraints(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
                BigClock(
                    face = if (isDark) colors.primary else colors.primaryContainer,
                    hands = if (isDark) colors.onPrimary else colors.onPrimaryContainer,
                    // Cut off further when the words need the room.
                    modifier = Modifier.offset(x = (24.dp + words + CLOCK_SIZE - maxWidth).coerceAtLeast(40.dp)),
                )
            }
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = stringResource(FEATURED.title),
                    modifier = Modifier.widthIn(max = words),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Button(
                    onClick = onClick,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) colors.onPrimaryContainer else colors.onPrimary,
                        contentColor = if (isDark) colors.primaryContainer else colors.primary,
                    ),
                ) {
                    Text(stringResource(R.string.choose_style))
                }
            }
        }
    }
}

/** Ten past ten, as clocks in pictures usually show. */
@Composable
private fun BigClock(face: Color, hands: Color, modifier: Modifier = Modifier) {
    Box(modifier.requiredSize(CLOCK_SIZE)) {
        listOf(
            Triple(R.drawable.clock_face_cookie, face, 0f),
            Triple(R.drawable.clock_dial_dots, hands, 0f),
            Triple(R.drawable.clock_hand_hour_bold, hands, 305f),
            Triple(R.drawable.clock_hand_minute_bold, hands, 60f),
        ).forEach { (drawing, color, angle) ->
            Image(painterResource(drawing), null, Modifier.fillMaxSize().rotate(angle), colorFilter = ColorFilter.tint(color))
        }
    }
}

@Composable
private fun Categories(selected: WidgetCategory?, onSelect: (WidgetCategory?) -> Unit) {
    FlowRow(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (listOf(null) + WidgetCategory.entries).forEach { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category?.label ?: R.string.category_all)) },
                shape = CircleShape,
            )
        }
    }
}

@Composable
private fun WidgetCard(kind: WidgetKind, style: WidgetStyle, onClick: () -> Unit) {
    Column(Modifier.clip(MaterialTheme.shapes.extraLarge).clickable(onClick = onClick)) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            WidgetPreview(
                widget = remember { kind.newWidget() },
                state = remember(style) { kind.cover(style).toPreferences() },
                size = DpSize(maxWidth.coerceAtMost(400.dp), when (kind) {
                    WidgetKind.Calendar -> 200.dp
                    WidgetKind.Forecast -> 170.dp
                    else -> 150.dp
                }),
            )
        }
        Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            Text(stringResource(kind.title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = kind.looks?.let { pluralStringResource(R.plurals.looks, it, it) } ?: stringResource(if (kind == WidgetKind.Forecast) R.string.forecast_both else kind.description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
