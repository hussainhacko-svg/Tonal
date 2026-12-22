package io.github.hussainhacko_svg.tonal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetPalette
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetTheme
import java.text.NumberFormat
import kotlin.math.roundToInt

/** Color, theme and opacity controls shared by every widget's configuration screen. */
@Composable
fun StyleOptions(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    OptionTitle(stringResource(R.string.option_color))
    FlowRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WidgetPalette.entries.forEach { palette ->
            PaletteSwatch(palette, style.theme, selected = palette == style.palette) {
                onChange(style.copy(palette = palette))
            }
        }
    }

    OptionTitle(stringResource(R.string.option_theme))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        WidgetTheme.entries.forEachIndexed { index, theme ->
            SegmentedButton(
                selected = theme == style.theme,
                onClick = { onChange(style.copy(theme = theme)) },
                shape = SegmentedButtonDefaults.itemShape(index, WidgetTheme.entries.size),
                icon = {},
            ) {
                Text(stringResource(theme.label))
            }
        }
    }

    val opacityTitle = stringResource(R.string.option_opacity)
    val opacityText = NumberFormat.getPercentInstance(LocalLocale.current.platformLocale).format(style.opacity / 100.0)
    OptionTitle(opacityTitle)
    Text(opacityText, style = MaterialTheme.typography.bodyLarge)
    val minimum = WidgetStyle.minOpacity(style.theme)
    val slider = remember(minimum) {
        SliderState(style.opacity.toFloat(), steps = (100 - minimum) / 5 - 1, trackRange = minimum.toFloat()..100f)
    }
    slider.value = style.opacity.toFloat()
    Slider(
        state = slider,
        onValueChange = { onChange(style.copy(requestedOpacity = it.roundToInt())) },
        modifier = Modifier.semantics {
            contentDescription = opacityTitle
            stateDescription = opacityText
        },
    )
}

@Composable
fun OptionTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun PaletteSwatch(palette: WidgetPalette, theme: WidgetTheme, selected: Boolean, onClick: () -> Unit) {
    val name = stringResource(palette.label)
    val colors = palette.colors(theme)
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name }
            .background(colorResource(colors.container))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // A dot in the text color marks the selection without relying on the border color alone.
        if (selected) {
            Box(Modifier.size(20.dp).background(colorResource(colors.onContainer), CircleShape))
        }
    }
}
