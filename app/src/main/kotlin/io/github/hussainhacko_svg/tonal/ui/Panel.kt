package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetStyle

/** The groups of options on a setup screen. */
enum class Panel(@param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    Place(R.string.option_place, R.drawable.ic_place),
    Look(R.string.option_battery_look, R.drawable.ic_look),
    Content(R.string.tab_content, R.drawable.ic_look),
    Color(R.string.tab_background, R.drawable.ic_color),
    Text(R.string.tab_text, R.drawable.ic_text),
    Shape(R.string.tab_shape, R.drawable.ic_shape),
    ;

    companion object {
        /** What every widget has. */
        val STYLE = listOf(Color, Text, Shape)
    }
}

/** The background of a panel's tile, and the color for text on it. */
@Composable
internal fun Panel.colors(): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    return when (this) {
        Panel.Place -> colors.surfaceContainerHigh to colors.onSurface
        Panel.Look, Panel.Content -> colors.secondaryContainer to colors.onSecondaryContainer
        Panel.Color -> colors.primary to colors.onPrimary
        Panel.Text -> colors.tertiaryContainer to colors.onTertiaryContainer
        Panel.Shape -> colors.primaryContainer to colors.onPrimaryContainer
    }
}

/** All panels as tiles that show what is chosen now. The place takes a row of its own. */
@Composable
internal fun PanelTiles(panels: List<Panel>, style: WidgetStyle, look: Painter?, place: String, onOpen: (Panel) -> Unit) {
    val (wide, others) = panels.partition { it == Panel.Place }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        (wide.map(::listOf) + others.chunked(2)).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { panel ->
                    val (color, onColor) = panel.colors()
                    Surface(
                        onClick = { onOpen(panel) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(30.dp),
                        color = color,
                        contentColor = onColor,
                    ) {
                        if (panel == Panel.Place) PlaceTile(place) else StyleTile(panel, style, look)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceTile(place: String) {
    Row(
        modifier = Modifier.heightIn(min = 72.dp).padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Panel.Place.icon), null, Modifier.size(28.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(Panel.Place.label), style = MaterialTheme.typography.titleMedium)
            Text(place, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun StyleTile(panel: Panel, style: WidgetStyle, look: Painter?) {
    Column(
        modifier = Modifier.heightIn(min = 108.dp).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.heightIn(min = 44.dp), contentAlignment = Alignment.CenterStart) {
            when {
                panel == Panel.Look && look != null -> Icon(look, null, Modifier.size(44.dp))
                panel == Panel.Color -> ColorDots(style)
                panel == Panel.Text -> Text(stringResource(R.string.text_sample), fontFamily = style.font.fontFamily, fontSize = 32.sp, maxLines = 1)
                else -> Icon(painterResource(panel.icon), null, Modifier.size(36.dp))
            }
        }
        Text(stringResource(panel.label), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
internal fun ColorDots(style: WidgetStyle) {
    val second = style.shownSecondColor.takeIf { style.gradient != GradientDirection.None }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOfNotNull(style.background, second, style.shownText, style.shownAccent).distinct().forEach {
            Box(Modifier.size(30.dp).background(style.shown(it), CircleShape).border(1.dp, LocalContentColor.current, CircleShape))
        }
    }
}

/** The tiles once one is open: a row to change between them without going back. */
@Composable
internal fun PanelTabs(panels: List<Panel>, selected: Panel, modifier: Modifier = Modifier, onSelect: (Panel) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        panels.forEach { panel ->
            val isSelected = panel == selected
            val shape = RoundedCornerShape(22.dp)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .selectable(isSelected, role = Role.Tab, onClick = { onSelect(panel) }),
                shape = shape,
                color = if (isSelected) colors.primary else colors.secondaryContainer,
                contentColor = if (isSelected) colors.onPrimary else colors.onSecondaryContainer,
            ) {
                Column(
                    modifier = Modifier.heightIn(min = 60.dp).padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                ) {
                    Icon(painterResource(panel.icon), null, Modifier.size(22.dp))
                    ShrinkingLabel(stringResource(panel.label))
                }
            }
        }
    }
}
