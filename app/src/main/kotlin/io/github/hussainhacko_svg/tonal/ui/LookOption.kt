package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.design.WidgetStyle

private val GAP = 8.dp

/**
 * One choice from a short list, shown as pictures with their names. The pictures are plain drawings
 * in the colors of the widget, which are easier to tell apart than small widgets.
 */
@Composable
fun <T> LookOption(
    /** Null for the main choice of a tab, which gets large pictures. */
    @StringRes title: Int?,
    choices: List<T>,
    selected: T,
    label: (T) -> Int,
    picture: @Composable (T) -> Painter,
    style: WidgetStyle,
    onSelect: (T) -> Unit,
) {
    if (title != null) OptionTitle(stringResource(title))
    val isLarge = title == null
    ChoiceGrid(
        choices = choices,
        minWidth = if (isLarge) 100.dp else 76.dp,
        maxColumns = if (!isLarge) 4 else if (choices.size <= 4) 2 else 3,
    ) { choice, modifier ->
        ChoiceCard(choice == selected, stringResource(label(choice)), modifier, { onSelect(choice) }) {
            LookPicture(picture(choice), style, if (isLarge) 88.dp else 56.dp)
        }
    }
}

@Composable
internal fun LookPicture(picture: Painter, style: WidgetStyle, size: Dp) {
    // The color of a clear widget says nothing about what is behind its text.
    val background = if (style.opacity < 50) Color(backdropColor(style).toArgb(LocalContext.current)) else style.shown(style.background)
    Image(
        painter = picture,
        contentDescription = null,
        modifier = Modifier.size(size).background(background, RoundedCornerShape(size / 4)).padding(size / 9),
        colorFilter = ColorFilter.tint(style.shown(style.shownText)),
    )
}

/** One choice from a short list, shown as small [picture]s with their names below. */
@Composable
internal fun <T> PictureOption(
    @StringRes title: Int,
    choices: List<T>,
    selected: T,
    label: (T) -> Int,
    picture: @Composable (T) -> Unit,
    onSelect: (T) -> Unit,
) {
    OptionTitle(stringResource(title))
    ChoiceGrid(choices, minWidth = 60.dp, maxColumns = choices.size) { choice, modifier ->
        val isSelected = choice == selected
        val shape = RoundedCornerShape(20.dp)
        Column(
            modifier = modifier
                // Less round at the bottom, to leave the name whole.
                .clip(RoundedCornerShape(20.dp, 20.dp, 4.dp, 4.dp))
                .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(choice) }),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val colors = MaterialTheme.colorScheme
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(shape)
                    .background(colors.surfaceContainer)
                    .border(if (isSelected) 3.dp else 1.dp, if (isSelected) colors.primary else colors.outlineVariant, shape),
                contentAlignment = Alignment.Center,
            ) {
                picture(choice)
            }
            Text(stringResource(label(choice)), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}

/** Equal columns, at least [minWidth] wide and wider with large text. */
@Composable
internal fun <T> ChoiceGrid(choices: List<T>, minWidth: Dp, maxColumns: Int, item: @Composable (T, Modifier) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fitting = ((maxWidth + GAP) / (minWidth * LocalDensity.current.fontScale + GAP)).toInt()
        val columns = fitting.coerceIn(minOf(2, maxColumns), maxColumns)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(GAP)) {
            choices.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                    row.forEach { item(it, Modifier.weight(1f)) }
                    // Keeps the last row as wide as the others.
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
internal fun ChoiceCard(isSelected: Boolean, label: String, modifier: Modifier, onClick: () -> Unit, picture: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier.clip(shape).selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        shape = shape,
        color = colors.surfaceContainer,
        contentColor = colors.onSurface,
        border = if (isSelected) BorderStroke(3.dp, colors.primary) else null,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            picture()
            Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}
