package io.github.hussainhacko_svg.tonal.ui

import android.graphics.Typeface
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import kotlinx.coroutines.launch

private val TABS = listOf(R.string.tab_background, R.string.tab_text, R.string.tab_shape)

/** The style controls shared by every widget's configuration screen. */
@Composable
fun StyleOptions(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    PrimaryTabRow(selectedTabIndex = tab) {
        TABS.forEachIndexed { index, title ->
            Tab(selected = tab == index, onClick = { tab = index }, text = { Text(stringResource(title)) })
        }
    }
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (tab) {
            0 -> BackgroundOptions(style, onChange)
            1 -> TextOptions(style, onChange)
            else -> ShapeOptions(style, onChange)
        }
    }
}

@Composable
private fun BackgroundOptions(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    ColorOption(R.string.option_color, style.background, WidgetColor.GRADES) { onChange(style.copy(background = it)) }
    PercentOption(R.string.option_opacity, style.opacity, minimum = 0) { onChange(style.copy(opacity = it)) }
    if (style.dependsOnWallpaper) {
        Text(
            text = stringResource(R.string.opacity_warning),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    ChoiceOption(R.string.option_gradient, GradientDirection.entries, style.gradient, { it.label }) {
        onChange(style.copy(gradient = it))
    }
    if (style.gradient != GradientDirection.None) {
        ColorOption(R.string.option_second_color, style.shownSecondColor, style.secondGrades) {
            onChange(style.copy(secondColor = it))
        }
    }
    if (style.canAdaptToDark) {
        SwitchOption(R.string.option_adapt_dark, style.adaptsToDark) { onChange(style.copy(adaptsToDark = it)) }
    }
}

@Composable
private fun TextOptions(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    ChoiceOption(R.string.option_font, WidgetFont.entries, style.font, { it.label }, { it.fontFamily }) {
        onChange(style.copy(font = it))
    }
    PercentOption(R.string.option_text_size, style.textSize, WidgetStyle.MIN_TEXT_SIZE) {
        onChange(style.copy(textSize = it))
    }
    ChoiceOption(R.string.option_alignment, WidgetAlignment.entries, style.alignment, { it.label }) {
        onChange(style.copy(alignment = it))
    }
    AutoColorOption(R.string.option_text_color, style.text, style.shownText, style.textGrades) {
        onChange(style.copy(text = it))
    }
    AutoColorOption(R.string.option_accent_color, style.accent, style.shownAccent, style.textGrades) {
        onChange(style.copy(accent = it))
    }
}

@Composable
private fun ShapeOptions(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    ChoiceOption(R.string.option_corners, WidgetCorners.entries, style.corners, { it.label }) {
        onChange(style.copy(corners = it))
    }
    ChoiceOption(R.string.option_border, WidgetBorder.entries, style.border, { it.label }) {
        onChange(style.copy(border = it))
    }
    if (style.border != WidgetBorder.None) {
        ColorOption(R.string.option_border_color, style.borderColor, WidgetColor.GRADES) {
            onChange(style.copy(borderColor = it))
        }
    }
}

/** Buttons to reuse this style for new widgets, or to go back to the original one. */
@Composable
fun StyleActions(
    style: WidgetStyle,
    onChange: (WidgetStyle) -> Unit,
    modifier: Modifier = Modifier,
    canReuse: Boolean = true,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf<WidgetStyle?>(null) }
    Column(modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (canReuse) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            DefaultStyle.save(context, style)
                            saved = style
                        }
                    },
                ) {
                    Text(stringResource(R.string.use_for_new))
                }
            }
            TextButton(onClick = { onChange(WidgetStyle()) }) { Text(stringResource(R.string.reset_style)) }
        }
        if (saved == style) {
            Text(
                text = stringResource(R.string.use_for_new_done),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private val WidgetFont.fontFamily: FontFamily
    get() = FontFamily(Typeface.create(familyName, Typeface.NORMAL))
