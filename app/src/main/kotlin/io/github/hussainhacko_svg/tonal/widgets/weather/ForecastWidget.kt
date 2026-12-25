package io.github.hussainhacko_svg.tonal.widgets.weather

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import androidx.glance.layout.width
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.StyledText
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetStyle

/** From this height, the widget has room for the present weather and more than one part. */
private val TALL = 190.dp

private val COLUMN = 50.dp
private val MIN_ROW = 22.dp
private val MAX_ROW = 40.dp
private val GAP = 6.dp
private val NARROW = 130.dp

class ForecastWidget : WeatherWidget<ForecastOptions>(
    configActivity = "io.github.hussainhacko_svg.tonal.ui.ForecastConfigActivity",
    readOptions = ForecastOptions::from,
) {
    @Composable
    override fun Content(options: ForecastOptions, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
        val style = options.style
        val isTall = space.height >= TALL
        val headerHeight = when {
            !isTall -> (space.height * 0.15f).coerceAtLeast(MIN_LINE)
            options.content == ForecastContent.Hours -> space.height * 0.45f
            else -> (space.height * 0.22f).coerceAtLeast(48.dp)
        }
        val body = DpSize(space.width, space.height - headerHeight - GAP)
        Column(GlanceModifier.fillMaxSize()) {
            if (isTall) {
                CurrentWeather(style, view, texts, DpSize(space.width, headerHeight), GlanceModifier.fillMaxWidth().height(headerHeight))
            } else {
                Header(style, texts, DpSize(space.width, headerHeight))
            }
            Spacer(GlanceModifier.height(GAP))
            when {
                options.content == ForecastContent.Hours || !isTall && options.content == ForecastContent.HoursAndDays ->
                    Hours(style, view, texts, body)
                !isTall -> DayColumns(style, view, texts, body)
                options.content == ForecastContent.Days -> DayRows(style, view, texts, body)
                else -> {
                    val hours = (body.height * 0.4f).coerceAtMost(110.dp)
                    Hours(style, view, texts, DpSize(body.width, hours))
                    Spacer(GlanceModifier.height(GAP))
                    DayRows(style, view, texts, DpSize(body.width, body.height - hours - GAP))
                }
            }
        }
    }
}

/** The place, and how old the weather is if that matters. */
@Composable
private fun Header(style: WidgetStyle, texts: WeatherTexts, size: DpSize) {
    Row(GlanceModifier.fillMaxWidth().height(size.height)) {
        val note = texts.note
        val placeWidth = if (note == null) size.width else size.width / 2
        StyledText(
            text = texts.place,
            style = style,
            color = style.shownAccent,
            modifier = GlanceModifier.width(placeWidth).height(size.height),
            alignment = if (note == null) style.alignment else WidgetAlignment.Start,
        )
        if (note != null) {
            StyledText(
                text = note,
                style = style,
                color = style.shownAccent,
                modifier = GlanceModifier.width(size.width - placeWidth).height(size.height),
                alignment = WidgetAlignment.End,
            )
        }
    }
}

@Composable
internal fun Hours(style: WidgetStyle, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
    val now = LocalContext.current.getString(R.string.now)
    val hours = listOf(view.current) + view.weather.hoursAfter(view.now)
    Columns(space, hours.size) { index, size ->
        val hour = hours[index]
        ForecastColumn(
            style = style,
            size = size,
            label = if (index == 0) now else texts.hour(hour.time),
            code = hour.code,
            isDay = hour.isDay,
            values = listOf(texts.temperature(hour.temperature)),
        )
    }
}

@Composable
private fun DayColumns(style: WidgetStyle, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
    val days = view.weather.daysFrom(view.now)
    Columns(space, days.size) { index, size ->
        val day = days[index]
        ForecastColumn(
            style = style,
            size = size,
            label = texts.day(day.time),
            code = day.code,
            isDay = true,
            // With both temperatures, a low widget would have no room for the picture.
            values = listOf(day.high, day.low).take(if (size.height < 76.dp) 1 else 2).map(texts::temperature),
        )
    }
}

/** As many columns as fit. Glance allows ten views in a row. */
@Composable
private fun Columns(space: DpSize, available: Int, column: @Composable (Int, DpSize) -> Unit) {
    val count = (space.width / COLUMN).toInt().coerceIn(2, 8).coerceAtMost(available)
    if (count == 0) return
    Row(GlanceModifier.fillMaxWidth().height(space.height)) {
        repeat(count) { column(it, DpSize(space.width / count, space.height)) }
    }
}

/** A label, an icon and one or two temperatures, of which the first is the main one. */
@Composable
private fun ForecastColumn(style: WidgetStyle, size: DpSize, label: String, code: Int, isDay: Boolean, values: List<String>) {
    // Kept small, so that short and long labels come out equally large.
    val textHeight = (size.height / (values.size + 3)).coerceAtLeast(MIN_LINE).coerceAtMost(24.dp)
    val labelHeight = textHeight.coerceAtMost(18.dp)
    val iconSize = min(size.height - labelHeight - textHeight * values.size - 4.dp, size.width - 8.dp)
    val textWidth = GlanceModifier.width(size.width - 4.dp)
    Column(
        modifier = GlanceModifier.width(size.width).height(size.height),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StyledText(label, style, style.shownAccent, textWidth.height(labelHeight), WidgetAlignment.Center)
        Spacer(GlanceModifier.height(2.dp))
        WeatherPicture(code, isDay, style, GlanceModifier.size(iconSize))
        Spacer(GlanceModifier.height(2.dp))
        values.forEachIndexed { index, value ->
            val color = if (index == 0) style.shownText else style.shownAccent
            StyledText(value, style, color, textWidth.height(textHeight), WidgetAlignment.Center)
        }
    }
}

@Composable
private fun DayRows(style: WidgetStyle, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
    val days = view.weather.daysFrom(view.now).take((space.height / MIN_ROW).toInt())
    if (days.isEmpty()) return
    // Two cells have no room for both temperatures.
    val isNarrow = space.width < NARROW
    val rowHeight = (space.height / days.size).coerceAtMost(MAX_ROW)
    val textHeight = (rowHeight * 0.8f).coerceAtMost(22.dp).coerceAtLeast(MIN_LINE)
    Column(GlanceModifier.fillMaxWidth().height(space.height), verticalAlignment = Alignment.CenterVertically) {
        for (day in days) {
            Row(GlanceModifier.fillMaxWidth().height(rowHeight), verticalAlignment = Alignment.CenterVertically) {
                fun part(share: Float) = GlanceModifier.width(space.width * share).height(textHeight)
                StyledText(texts.day(day.time), style, style.shownText, part(0.4f), WidgetAlignment.Start)
                WeatherPicture(day.code, isDay = true, style, part(0.2f).height(rowHeight - 4.dp))
                StyledText(texts.temperature(day.high), style, style.shownText, part(if (isNarrow) 0.4f else 0.2f), WidgetAlignment.End)
                if (!isNarrow) StyledText(texts.temperature(day.low), style, style.shownAccent, part(0.2f), WidgetAlignment.End)
            }
        }
    }
}
