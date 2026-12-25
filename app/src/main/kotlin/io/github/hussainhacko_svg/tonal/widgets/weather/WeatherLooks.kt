package io.github.hussainhacko_svg.tonal.widgets.weather

import android.widget.RemoteViews
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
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

enum class WeatherLook(@param:StringRes val label: Int) {
    Standard(R.string.weather_look_standard),
    Temperature(R.string.weather_look_temperature),
    Picture(R.string.weather_look_picture),
    Card(R.string.weather_look_card),
}

private val GAP = 6.dp

/** The least room that the looks other than the standard one need. */
private val MIN_LOOK = DpSize(70.dp, 48.dp)
private val MIN_CARD = DpSize(120.dp, 84.dp)

/** From this height, a card has room for the coming hours. */
private val CARD_WITH_HOURS = 130.dp

internal fun WeatherLook.fits(space: DpSize): Boolean {
    val least = if (this == WeatherLook.Card) MIN_CARD else MIN_LOOK
    return this == WeatherLook.Standard || space.width >= least.width && space.height >= least.height
}

/** For one cell: the picture and the temperature. How old the weather is matters more than the picture. */
@Composable
internal fun TinyWeather(style: WidgetStyle, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
    val isWide = space.width >= space.height * 1.5f
    val first = if (isWide) DpSize(space.width * 0.45f, space.height) else DpSize(space.width, space.height / 2)
    val second = if (isWide) DpSize(space.width * 0.55f, space.height) else first
    val top: @Composable () -> Unit = {
        if (view.isOld) {
            StyledText(texts.age(isShort = first.width < 44.dp), style, style.shownAccent, GlanceModifier.size(first.width, first.height), WidgetAlignment.Center)
        } else {
            WeatherPicture(view.current.code, view.current.isDay, style, GlanceModifier.size(first.width, first.height))
        }
    }
    val bottom: @Composable () -> Unit = {
        StyledText(texts.temperature(view.current.temperature), style, style.shownText, GlanceModifier.size(second.width, second.height), WidgetAlignment.Center)
    }
    if (isWide) {
        Row(GlanceModifier.fillMaxSize()) {
            top()
            bottom()
        }
    } else {
        Column(GlanceModifier.fillMaxSize()) {
            top()
            bottom()
        }
    }
}

internal val WidgetStyle.position: Alignment.Horizontal
    get() = when (alignment) {
        WidgetAlignment.Start -> Alignment.Start
        WidgetAlignment.Center -> Alignment.CenterHorizontally
        WidgetAlignment.End -> Alignment.End
    }

/** The temperature as large as possible, with a line about the weather below it. */
@Composable
internal fun TemperatureLook(style: WidgetStyle, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
    val line = (space.height * 0.2f).coerceAtLeast(MIN_LINE).coerceAtMost(28.dp)
    val icon = line * 1.2f
    val hasPlace = space.height >= line * 5
    val top = space.height - icon - if (hasPlace) line else 0.dp
    val words = texts.note ?: texts.condition(view.current.code)
    // Text fills the width it is given, so to stay next to the picture it gets about what it needs.
    val wordsWidth = min(space.width - icon - GAP, line * 0.42f * words.length)
    Column(GlanceModifier.fillMaxSize()) {
        StyledText(texts.temperature(view.current.temperature), style, style.shownText, GlanceModifier.fillMaxWidth().height(top))
        Row(GlanceModifier.fillMaxWidth().height(icon), horizontalAlignment = style.position, verticalAlignment = Alignment.CenterVertically) {
            WeatherPicture(view.current.code, view.current.isDay, style, GlanceModifier.size(icon))
            Spacer(GlanceModifier.width(GAP))
            StyledText(
                text = words,
                style = style,
                color = style.shownAccent,
                modifier = GlanceModifier.width(wordsWidth).height(line),
                alignment = if (style.alignment == WidgetAlignment.End) WidgetAlignment.End else WidgetAlignment.Start,
            )
        }
        if (hasPlace) StyledText(texts.place, style, style.shownAccent, GlanceModifier.fillMaxWidth().height(line))
    }
}

/** The picture as large as possible. In a wide widget it is at the end, opposite the words. */
@Composable
internal fun PictureLook(style: WidgetStyle, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
    val words = texts.note ?: texts.condition(view.current.code)
    val temperature = texts.temperature(view.current.temperature)
    if (space.width >= space.height * 1.4f) {
        val icon = min(space.height, space.width * 0.5f)
        val rest = space.width - icon - GAP
        val line = (space.height * 0.25f).coerceAtLeast(MIN_LINE).coerceAtMost(28.dp)
        Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Column(GlanceModifier.width(rest).height(space.height), verticalAlignment = Alignment.CenterVertically) {
                val height = min(space.height - line, rest * 0.7f)
                StyledText(temperature, style, style.shownText, GlanceModifier.fillMaxWidth().height(height))
                StyledText(words, style, style.shownAccent, GlanceModifier.fillMaxWidth().height(line))
            }
            Spacer(GlanceModifier.width(GAP))
            WeatherPicture(view.current.code, view.current.isDay, style, GlanceModifier.size(icon))
        }
    } else {
        val line = (space.height * 0.13f).coerceAtLeast(MIN_LINE).coerceAtMost(24.dp)
        val height = (space.height * 0.24f).coerceAtLeast(MIN_LINE)
        val picture = space.height - height - line
        Column(GlanceModifier.fillMaxSize(), horizontalAlignment = style.position) {
            WeatherPicture(view.current.code, view.current.isDay, style, GlanceModifier.width(min(picture, space.width)).height(picture))
            StyledText(temperature, style, style.shownText, GlanceModifier.fillMaxWidth().height(height))
            StyledText(words, style, style.shownAccent, GlanceModifier.fillMaxWidth().height(line))
        }
    }
}

/** The place, today's highest and lowest temperature, the present weather, and the coming hours in a panel. */
@Composable
internal fun CardLook(style: WidgetStyle, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize) {
    val header = (space.height * 0.14f).coerceAtLeast(MIN_LINE).coerceAtMost(22.dp)
    val hours = if (space.height >= CARD_WITH_HOURS) (space.height * 0.42f).coerceAtMost(110.dp) else 0.dp
    val middle = space.height - header - hours - if (hours > 0.dp) GAP else 0.dp
    val today = view.weather.daysFrom(view.now).firstOrNull()
    Column(GlanceModifier.fillMaxSize()) {
        Row(GlanceModifier.fillMaxWidth().height(header)) {
            val range = if (today == null) 0.dp else space.width * 0.4f
            StyledText(texts.place, style, style.shownAccent, GlanceModifier.width(space.width - range).height(header), WidgetAlignment.Start)
            if (today != null) {
                val text = "${texts.temperature(today.high)} / ${texts.temperature(today.low)}"
                StyledText(text, style, style.shownAccent, GlanceModifier.width(range).height(header), WidgetAlignment.End)
            }
        }
        Row(GlanceModifier.fillMaxWidth().height(middle), verticalAlignment = Alignment.CenterVertically) {
            val icon = min(middle, space.width * 0.32f)
            val rest = space.width - icon - GAP
            val line = (middle * 0.3f).coerceAtLeast(MIN_LINE).coerceAtMost(24.dp)
            WeatherPicture(view.current.code, view.current.isDay, style, GlanceModifier.size(icon))
            Spacer(GlanceModifier.width(GAP))
            Column(GlanceModifier.width(rest).height(middle), verticalAlignment = Alignment.CenterVertically) {
                StyledText(texts.temperature(view.current.temperature), style, style.shownText, GlanceModifier.fillMaxWidth().height(middle - line))
                StyledText(texts.note ?: texts.condition(view.current.code), style, style.shownAccent, GlanceModifier.fillMaxWidth().height(line))
            }
        }
        if (hours > 0.dp) {
            Spacer(GlanceModifier.height(GAP))
            Box(GlanceModifier.fillMaxWidth().height(hours), contentAlignment = Alignment.Center) {
                val panel = RemoteViews(LocalContext.current.packageName, R.layout.weather_panel).apply {
                    style.panel.applyTo(this, R.id.weather_panel, "setColorFilter", style.swapsInDark)
                }
                AndroidRemoteViews(panel, GlanceModifier.fillMaxSize())
                Column(GlanceModifier.width(space.width - 8.dp).height(hours - 8.dp)) {
                    Hours(style, view, texts, DpSize(space.width - 8.dp, hours - 8.dp))
                }
            }
        }
    }
}
