package io.github.hussainhacko_svg.tonal.ui

import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle

/** Shared by every widget's setup screen. */
@Composable
internal fun BackgroundOptions(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    ColorOption(null, style.background, WidgetColor.GRADES) { onChange(style.copy(background = it)) }
    OpacityOption(style, onChange)
    PictureOption(R.string.option_gradient, GradientDirection.entries, style.gradient, { it.label }, { GradientPicture(style, it) }) {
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

/** Shared by every widget's setup screen. */
@Composable
internal fun TextOptions(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    FontOption(style.font) { onChange(style.copy(font = it)) }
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

/** Shared by every widget's setup screen. */
@Composable
internal fun ShapeOptions(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    PictureOption(R.string.option_corners, WidgetCorners.entries, style.corners, { it.label }, { CornerPicture(it) }) {
        onChange(style.copy(corners = it))
    }
    PictureOption(R.string.option_border, WidgetBorder.entries, style.border, { it.label }, { BorderPicture(it) }) {
        onChange(style.copy(border = it))
    }
    if (style.border != WidgetBorder.None) {
        ColorOption(R.string.option_border_color, style.borderColor, WidgetColor.GRADES) {
            onChange(style.copy(borderColor = it))
        }
    }
}

/** How much of the wallpaper shows through, with a warning when that can make text hard to read. */
@Composable
internal fun OpacityOption(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    PercentOption(R.string.option_opacity, style.opacity, minimum = 0) { onChange(style.copy(opacity = it)) }
    if (style.dependsOnWallpaper) {
        Text(
            text = stringResource(R.string.opacity_warning),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Each font shows what a clock looks like in it. */
@Composable
private fun FontOption(selected: WidgetFont, onSelect: (WidgetFont) -> Unit) {
    val sample = String.format(LocalLocale.current.platformLocale, "%1\$d:%1\$d", 10)
    ChoiceGrid(WidgetFont.entries, minWidth = 96.dp, maxColumns = 3) { font, modifier ->
        ChoiceCard(font == selected, stringResource(font.label), modifier, { onSelect(font) }) {
            Text(sample, fontFamily = font.fontFamily, fontSize = 26.sp, maxLines = 1)
        }
    }
}

@Composable
private fun GradientPicture(style: WidgetStyle, direction: GradientDirection) {
    val colors = listOf(style.shown(style.background), style.shown(style.shownSecondColor))
    val isMirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    val start = if (isMirrored) Float.POSITIVE_INFINITY else 0f
    val end = if (isMirrored) 0f else Float.POSITIVE_INFINITY
    val brush = when (direction) {
        GradientDirection.None -> SolidColor(colors.first())
        GradientDirection.Down -> Brush.verticalGradient(colors)
        GradientDirection.Across -> Brush.horizontalGradient(colors, start, end)
        GradientDirection.Diagonal -> Brush.linearGradient(colors, Offset(start, 0f), Offset(end, Float.POSITIVE_INFINITY))
    }
    // The gap lets the selection show around any color.
    Box(Modifier.fillMaxSize().padding(6.dp).background(brush, RoundedCornerShape(14.dp)))
}

@Composable
private fun CornerPicture(corners: WidgetCorners) {
    val radius = when (corners) {
        WidgetCorners.Square -> 0.dp
        WidgetCorners.Slight -> 5.dp
        WidgetCorners.System -> 11.dp
        WidgetCorners.Round -> 16.dp
        WidgetCorners.Full -> 20.dp
    }
    Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(radius)))
}

@Composable
private fun BorderPicture(border: WidgetBorder) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    val width = when (border) {
        WidgetBorder.None -> 0.dp
        WidgetBorder.Thin -> 2.dp
        WidgetBorder.Medium -> 4.dp
        WidgetBorder.Thick -> 7.dp
    }
    Box(
        Modifier.size(40.dp).background(colors.primaryContainer, shape)
            .then(if (border == WidgetBorder.None) Modifier else Modifier.border(width, colors.primary, shape)),
    )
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
    var naming by rememberSaveable { mutableStateOf(false) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    val library = rememberLibrary()
    if (naming) NameStyleDialog(style, onClose = { naming = false })
    if (choosing) StylePicker(library, { choosing = false }) {
        onChange(it.style)
        choosing = false
    }
    Column(modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CollectionButton(R.string.save_style) { naming = true }
            if (library != null && library.entries.isNotEmpty()) {
                CollectionButton(R.string.saved_styles) { choosing = true }
            }
            CopyStyleButton(style)
            library?.copied?.let { copied ->
                TextButton({ onChange(copied) }, Modifier.heightIn(min = 48.dp), enabled = copied != style) {
                    Text(stringResource(R.string.paste_style))
                }
            }
            if (canReuse) {
                OutlinedButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = {
                        scope.writeStyle(context) {
                            DefaultStyle.save(context, style)
                            saved = style
                        }
                    },
                ) {
                    Text(stringResource(R.string.use_for_new))
                }
            }
            TextButton(onClick = { onChange(WidgetStyle()) }, Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.reset_style)) }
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

internal val WidgetFont.fontFamily: FontFamily
    get() = FontFamily(Typeface.create(familyName, Typeface.NORMAL))
