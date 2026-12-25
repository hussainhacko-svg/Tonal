package io.github.hussainhacko_svg.tonal.widgets.weather

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import androidx.glance.layout.width
import io.github.hussainhacko_svg.tonal.design.StyledText
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetStyle

/** The least height for the temperature. */
private val MIN_TEMPERATURE = 20.dp

private val GAP = 6.dp

class CurrentWeatherWidget : WeatherWidget<CurrentWeatherOptions>(
    configActivity = "io.github.hussainhacko_svg.tonal.ui.CurrentWeatherConfigActivity",
    readOptions = CurrentWeatherOptions::from,
) {
    @Composable
    override fun Content(options: CurrentWeatherOptions, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
        val size = LocalSize.current
        val style = options.style
        when (options.look.takeIf { it.fits(space) } ?: WeatherLook.Standard) {
            WeatherLook.Temperature -> TemperatureLook(style, view, texts, space)
            WeatherLook.Picture -> PictureLook(style, view, texts, space)
            WeatherLook.Card -> CardLook(style, view, texts, space)
            WeatherLook.Standard -> if (isTiny(size)) TinyWeather(style, view, texts, space) else CurrentWeather(style, view, texts, space)
        }
    }
}

/** The present weather. Also the top of a large forecast. */
@Composable
internal fun CurrentWeather(
    style: WidgetStyle,
    view: WeatherView.Ready,
    texts: WeatherTexts,
    space: DpSize,
    modifier: GlanceModifier = GlanceModifier.fillMaxSize(),
) {
    val lineHeight = (space.height * 0.17f).coerceAtLeast(MIN_LINE)
    val count = ((space.height - MIN_TEMPERATURE) / lineHeight).toInt().coerceIn(0, 3)
    val condition = texts.condition(view.current.code)
    // How old the weather is matters most, but reads best at the end.
    val important = listOfNotNull(texts.note, condition, texts.place).take(count)
    val lines = listOfNotNull(condition, texts.place, texts.note).filter { it in important }
    val top = space.height - lineHeight * lines.size

    if (space.width >= space.height * 1.7f) {
        // On a very low widget with old weather, the time of the weather matters more than the picture.
        val hasIcon = count > 0 || texts.note == null || space.height >= MIN_LINE * 2
        val icon = if (hasIcon) min(space.height, space.width * 0.35f) else 0.dp
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            if (hasIcon) {
                Icon(style, view, icon)
                Spacer(GlanceModifier.width(GAP))
            }
            val rest = if (hasIcon) space.width - icon - GAP else space.width
            if (count == 0 && texts.note != null) {
                // The note has to fit beside the temperature.
                val hasTwoLines = space.height >= MIN_LINE * 2
                Temperature(style, view, texts, DpSize(rest * 0.45f, top), WidgetAlignment.Start)
                StyledText(
                    text = if (hasTwoLines) texts.note else texts.shortNote.orEmpty(),
                    style = style,
                    color = style.shownAccent,
                    modifier = GlanceModifier.width(rest * 0.55f).height(space.height),
                    alignment = WidgetAlignment.End,
                    lines = if (hasTwoLines) 2 else 1,
                )
            } else {
                Column(GlanceModifier.width(rest).height(space.height)) {
                    Temperature(style, view, texts, DpSize(rest, top), WidgetAlignment.Start)
                    Lines(style, lines, condition, lineHeight, WidgetAlignment.Start)
                }
            }
        }
    } else {
        val icon = min(top, space.width * 0.45f)
        val temperature = min(space.width - icon - GAP, top * 1.5f)
        Column(modifier) {
            Row(
                modifier = GlanceModifier.fillMaxWidth().height(top),
                horizontalAlignment = style.position,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(style, view, icon)
                Spacer(GlanceModifier.width(GAP))
                Temperature(style, view, texts, DpSize(temperature, top), WidgetAlignment.Start)
            }
            Lines(style, lines, condition, lineHeight, style.alignment)
        }
    }
}

@Composable
private fun Icon(style: WidgetStyle, view: WeatherView.Ready, size: Dp) =
    WeatherPicture(view.current.code, view.current.isDay, style, GlanceModifier.size(size))

@Composable
private fun Temperature(
    style: WidgetStyle,
    view: WeatherView.Ready,
    texts: WeatherTexts,
    size: DpSize,
    alignment: WidgetAlignment,
) = StyledText(
    text = texts.temperature(view.current.temperature),
    style = style,
    color = style.shownText,
    modifier = GlanceModifier.size(size.width, size.height),
    alignment = alignment,
)

@Composable
private fun Lines(style: WidgetStyle, lines: List<String>, main: String, height: Dp, alignment: WidgetAlignment) {
    for (line in lines) {
        StyledText(
            text = line,
            style = style,
            color = if (line == main) style.shownText else style.shownAccent,
            modifier = GlanceModifier.fillMaxWidth().height(height),
            alignment = alignment,
        )
    }
}
