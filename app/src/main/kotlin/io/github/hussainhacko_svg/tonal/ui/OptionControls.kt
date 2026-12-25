package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import java.text.NumberFormat
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun OptionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
    )
}

/** One choice from a short list, shown as chips. */
@Composable
fun <T> ChoiceOption(
    @StringRes title: Int,
    choices: List<T>,
    selected: T,
    label: (T) -> Int,
    fontFamily: (T) -> FontFamily? = { null },
    onSelect: (T) -> Unit,
) {
    OptionTitle(stringResource(title))
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { choice ->
            FilterChip(
                selected = choice == selected,
                onClick = { onSelect(choice) },
                label = { Text(stringResource(label(choice)), fontFamily = fontFamily(choice)) },
            )
        }
    }
}

@Composable
fun SwitchOption(@StringRes title: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(title),
            modifier = Modifier.weight(1f).padding(end = 16.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** A percentage from [minimum] to 100, in steps of 5. */
@Composable
fun PercentOption(@StringRes title: Int, value: Int, minimum: Int, onChange: (Int) -> Unit) {
    val name = stringResource(title)
    val text = NumberFormat.getPercentInstance(LocalLocale.current.platformLocale).format(value / 100.0)
    val state = remember(minimum) {
        SliderState(value.toFloat(), steps = (100 - minimum) / 5 - 1, trackRange = minimum.toFloat()..100f)
    }
    state.value = value.toFloat()
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OptionTitle(name)
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
    Slider(
        state = state,
        onValueChange = { onChange(it.roundToInt()) },
        modifier = Modifier.semantics {
            contentDescription = name
            stateDescription = text
        },
        // Dots for every step would only distract.
        track = { SliderDefaults.Track(it, drawTick = { _, _ -> }) },
    )
}

/** A color family, then one of its [grades]. Needs no [title] right below a tab that already says it. */
@Composable
fun ColorOption(@StringRes title: Int?, selected: WidgetColor, grades: List<Int>, onSelect: (WidgetColor) -> Unit) {
    if (title != null) OptionTitle(stringResource(title))
    ColorPicker(selected, grades, onSelect)
}

/** Like [ColorOption], with an automatic choice. [shown] is the color in use, chosen or not. */
@Composable
fun AutoColorOption(
    @StringRes title: Int,
    chosen: WidgetColor?,
    shown: WidgetColor,
    grades: List<Int>,
    onSelect: (WidgetColor?) -> Unit,
) {
    OptionTitle(stringResource(title))
    FilterChip(
        selected = chosen == null,
        onClick = { onSelect(if (chosen == null) shown else null) },
        label = { Text(stringResource(R.string.color_auto)) },
    )
    ColorPicker(shown.takeIf { chosen != null }, grades, onSelect)
}

@Composable
private fun ColorPicker(selected: WidgetColor?, grades: List<Int>, onSelect: (WidgetColor) -> Unit) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SwatchRow {
            ColorFamily.entries.forEach { family ->
                // A new family keeps the current grade, or the nearest one on offer.
                val grade = grades.minBy { abs(it - (selected?.grade ?: grades[grades.size / 2])) }
                Swatch(
                    // A middle grade shows best which color this is.
                    color = Color(WidgetColor(family, 70).toArgb(context)),
                    mark = Color(WidgetColor(family, 10).toArgb(context)),
                    name = stringResource(family.label),
                    selected = family == selected?.family,
                    shape = CircleShape,
                    onClick = { onSelect(WidgetColor(family, grade)) },
                )
            }
        }
        if (selected != null) {
            Text(stringResource(R.string.option_shade), style = MaterialTheme.typography.labelLarge)
            SwatchRow {
                grades.forEachIndexed { index, grade ->
                    val color = selected.withGrade(grade)
                    Swatch(
                        color = Color(color.toArgb(context)),
                        mark = Color(selected.withGrade(if (color.isLight) 10 else 99).toArgb(context)),
                        name = stringResource(R.string.color_shade, stringResource(color.family.label), index + 1),
                        selected = grade == selected.grade,
                        shape = RoundedCornerShape(12.dp),
                        onClick = { onSelect(color) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SwatchRow(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

/** A dot marks the selection, so it does not depend on telling border colors apart. */
@Composable
private fun Swatch(
    color: Color,
    mark: Color,
    name: String,
    selected: Boolean,
    shape: Shape,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name }
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Box(Modifier.size(16.dp).background(mark, CircleShape))
    }
}
