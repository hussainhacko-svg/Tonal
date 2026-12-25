package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp

/**
 * One choice from a short list, shown as pictures with their names. The pictures are plain drawings
 * in one color, which are easier to tell apart than small widgets.
 */
@Composable
fun <T> LookOption(
    /** Null right below a tab that already says it. */
    @StringRes title: Int?,
    choices: List<T>,
    selected: T,
    label: (T) -> Int,
    picture: @Composable (T) -> Painter,
    onSelect: (T) -> Unit,
) {
    if (title != null) OptionTitle(stringResource(title))
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Wide enough for the longest word with large text.
        val columns = ((maxWidth + GAP) / (84.dp * LocalDensity.current.fontScale + GAP)).toInt().coerceIn(2, 6)
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(GAP),
            verticalArrangement = Arrangement.spacedBy(GAP),
            maxItemsInEachRow = columns,
        ) {
            choices.forEach { choice ->
                Look(choice == selected, stringResource(label(choice)), picture(choice), Modifier.weight(1f)) { onSelect(choice) }
            }
            // Keeps the last row as wide as the others.
            repeat((columns - choices.size % columns) % columns) { Spacer(Modifier.weight(1f)) }
        }
    }
}

private val GAP = 8.dp

@Composable
private fun Look(isSelected: Boolean, label: String, picture: Painter, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (isSelected) colors.secondaryContainer else colors.surfaceContainer,
        contentColor = if (isSelected) colors.onSecondaryContainer else colors.onSurface,
        border = if (isSelected) BorderStroke(2.dp, colors.primary) else null,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Image(
                painter = picture,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                colorFilter = ColorFilter.tint(if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant),
            )
            Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}
