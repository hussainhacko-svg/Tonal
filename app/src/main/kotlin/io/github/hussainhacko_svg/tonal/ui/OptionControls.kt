package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/** One choice from a short list: side by side when that fits, or else as chips. */
@Composable
fun <T> ChoiceOption(
    @StringRes title: Int,
    choices: List<T>,
    selected: T,
    label: (T) -> Int,
    onSelect: (T) -> Unit,
) {
    OptionTitle(stringResource(title))
    if (choices.size <= 3 && LocalDensity.current.fontScale <= 1.3f) {
        Segments(choices, selected, label, onSelect)
        return
    }
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { choice ->
            FilterChip(
                selected = choice == selected,
                onClick = { onSelect(choice) },
                label = { Text(stringResource(label(choice))) },
            )
        }
    }
}

@Composable
private fun <T> Segments(choices: List<T>, selected: T, label: (T) -> Int, onSelect: (T) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().background(colors.surfaceContainer, CircleShape).padding(4.dp).selectableGroup()) {
        choices.forEach { choice ->
            val isSelected = choice == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (isSelected) colors.primary else Color.Transparent)
                    .selectable(isSelected, role = Role.RadioButton, onClick = { onSelect(choice) })
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                ShrinkingLabel(stringResource(label(choice)), if (isSelected) colors.onPrimary else colors.onSurface)
            }
        }
    }
}

/** One line that shrinks rather than breaking a word. */
@Composable
internal fun ShrinkingLabel(text: String, color: Color = LocalContentColor.current) {
    val style = MaterialTheme.typography.labelLarge
    Text(
        text = text,
        color = color,
        style = style,
        textAlign = TextAlign.Center,
        autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = style.fontSize),
        maxLines = 1,
    )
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

private val THUMB = 28.dp

/** A percentage from [minimum] to 100, in steps of 5, as a wide bar with its name in it. */
@Composable
fun PercentOption(@StringRes title: Int, value: Int, minimum: Int, onChange: (Int) -> Unit) {
    val name = stringResource(title)
    val text = NumberFormat.getPercentInstance(LocalLocale.current.platformLocale).format(value / 100.0)
    val state = remember(minimum) {
        SliderState(value.toFloat(), steps = (100 - minimum) / 5 - 1, trackRange = minimum.toFloat()..100f)
    }
    state.value = value.toFloat()
    val colors = MaterialTheme.colorScheme
    Slider(
        state = state,
        onValueChange = { onChange(it.roundToInt()) },
        modifier = Modifier.semantics {
            contentDescription = name
            stateDescription = text
        },
        // The end of the filled part shows the value.
        thumb = { Spacer(Modifier.size(THUMB)) },
        track = {
            val filled = (value - minimum) / (100f - minimum)
            Row(
                modifier = Modifier
                    .bleed(THUMB / 2)
                    .heightIn(min = 60.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surfaceContainerHigh)
                    .drawBehind {
                        val thumb = THUMB.toPx()
                        val end = thumb + (size.width - thumb) * filled
                        val edge = 4.dp.toPx()
                        val isMirrored = layoutDirection == LayoutDirection.Rtl
                        fun fill(color: Color, from: Float, to: Float) =
                            drawRect(color, Offset(if (isMirrored) size.width - to else from, 0f), Size(to - from, size.height))
                        fill(colors.primaryContainer, 0f, end)
                        if (filled < 1f) fill(colors.primary, end - edge, end)
                    }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(name, Modifier.weight(1f), colors.onSurface, style = MaterialTheme.typography.titleSmall)
                Text(text, color = colors.onSurface, style = MaterialTheme.typography.titleSmall)
            }
        },
    )
}

/** Lets something reach past the padding around it, on both sides. */
internal fun Modifier.bleed(amount: Dp) = layout { measurable, constraints ->
    val side = amount.roundToPx()
    val width = constraints.maxWidth + 2 * side
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-side, 0) }
}

/** The space at the sides of a list of options. Rows that scroll sideways reach past it. */
internal val OPTION_MARGIN = 16.dp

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
    ColorPicker(shown.takeIf { chosen != null }, grades, onSelect) {
        FilterChip(
            selected = chosen == null,
            onClick = { onSelect(if (chosen == null) shown else null) },
            label = { Text(stringResource(R.string.color_auto)) },
            shape = CircleShape,
        )
    }
}

@Composable
private fun ColorPicker(
    selected: WidgetColor?,
    grades: List<Int>,
    onSelect: (WidgetColor) -> Unit,
    first: (@Composable () -> Unit)? = null,
) {
    val context = LocalContext.current
    // Starts with the selected color in view.
    val before = with(LocalDensity.current) { (56.dp * (ColorFamily.entries.indexOf(selected?.family) - 2)).roundToPx() }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .bleed(OPTION_MARGIN)
                .horizontalScroll(rememberScrollState(before.coerceAtLeast(0)))
                .padding(horizontal = OPTION_MARGIN)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            first?.invoke()
            ColorFamily.entries.forEach { family ->
                // A new family keeps the current grade, or the nearest one on offer.
                val grade = grades.minBy { abs(it - (selected?.grade ?: grades[grades.size / 2])) }
                Swatch(
                    // A middle grade shows best which color this is.
                    color = Color(WidgetColor(family, 70).toArgb(context)),
                    mark = Color(WidgetColor(family, 10).toArgb(context)),
                    name = stringResource(family.label),
                    selected = family == selected?.family,
                    onClick = { onSelect(WidgetColor(family, grade)) },
                )
            }
        }
        if (selected != null && grades.size > 1) ShadeSlider(selected, grades, onSelect)
    }
}

/** All grades side by side. A slider, because ten separate buttons would be too narrow to tap. */
@Composable
private fun ShadeSlider(selected: WidgetColor, grades: List<Int>, onSelect: (WidgetColor) -> Unit) {
    val context = LocalContext.current
    val index = grades.indices.minBy { abs(grades[it] - selected.grade) }
    val title = stringResource(R.string.option_shade)
    val name = stringResource(R.string.color_shade, stringResource(selected.family.label), index + 1)
    val state = remember(grades.size) {
        SliderState(index.toFloat(), steps = grades.size - 2, trackRange = 0f..(grades.size - 1).toFloat())
    }
    state.value = index.toFloat()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // As wide as one grade, so that the mark is always in the middle of it.
        val grade = maxWidth / grades.size
        Slider(
            state = state,
            onValueChange = { onSelect(selected.withGrade(grades[it.roundToInt()])) },
            modifier = Modifier.semantics {
                contentDescription = title
                stateDescription = name
            },
            thumb = {
                Box(Modifier.size(grade, 48.dp), contentAlignment = Alignment.Center) {
                    val mark = selected.withGrade(if (selected.isLight) 10 else 99)
                    Box(Modifier.size(20.dp).background(Color(mark.toArgb(context)), CircleShape))
                }
            },
            track = {
                Row(
                    Modifier.bleed(grade / 2).height(48.dp).clip(CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                ) {
                    grades.forEach { Box(Modifier.weight(1f).fillMaxHeight().background(Color(selected.withGrade(it).toArgb(context)))) }
                }
            },
        )
    }
}

/** A dot marks the selection, so it does not depend on telling border colors apart. */
@Composable
private fun Swatch(
    color: Color,
    mark: Color,
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name }
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Box(Modifier.size(16.dp).background(mark, CircleShape))
    }
}
