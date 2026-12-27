package io.github.hussainhacko_svg.tonal

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.withTranslation
import androidx.glance.appwidget.GlanceAppWidget
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.SystemLocale
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.Battery
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryLook
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryMonitor
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidget
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.PowerState
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarLook
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarOptions
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarWidget
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClock
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockFace
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockHands
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockMarkers
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalLook
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidget
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastContent
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherLook
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherPictures
import java.io.File
import java.util.Locale
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Draws widgets at every size for a person to look at: one row each for light and dark, English
 * and Arabic, normal and 200% font size. The pictures end up in the app's files/sheets folder.
 */
@RunWith(AndroidJUnit4::class)
class ContactSheets {
    @Test
    fun analogClock() = draw(
        "analog",
        SMALL_SIZES + listOf(DpSize(70.dp, 70.dp), DpSize(150.dp, 170.dp), DpSize(320.dp, 170.dp)),
        { AnalogClock() },
        AnalogClockOptions(),
        AnalogClockOptions(WidgetStyle(opacity = 0), ClockFace.Clover, ClockMarkers.Numbers, showSeconds = true),
        AnalogClockOptions(BLUE, ClockFace.Flower, ClockMarkers.Lines),
        AnalogClockOptions(face = ClockFace.Square, markers = ClockMarkers.Numbers),
        AnalogClockOptions(face = ClockFace.Pill, markers = ClockMarkers.Quarters, hands = ClockHands.Bold),
        AnalogClockOptions(BLUE, ClockFace.Sun, ClockMarkers.Minutes, showSeconds = true, hands = ClockHands.Slim),
        AnalogClockOptions(face = ClockFace.Circle, markers = ClockMarkers.Numbers, hands = ClockHands.Classic),
    )

    @Test
    fun digitalClock() = draw(
        "digital",
        SMALL_SIZES + listOf(DpSize(150.dp, 170.dp), DpSize(320.dp, 90.dp), DpSize(320.dp, 170.dp)),
        { DigitalClock() },
        *DigitalLook.entries.map { DigitalClockOptions(look = it) }.toTypedArray(),
    )

    @Test
    fun battery() {
        val realRead = BatteryMonitor.read
        BatteryMonitor.read = { Battery(72, PowerState.Charging) }
        try {
            drawBattery()
        } finally {
            BatteryMonitor.read = realRead
        }
    }

    private fun drawBattery() = draw(
        "battery",
        SMALL_SIZES + listOf(DpSize(70.dp, 90.dp), DpSize(150.dp, 170.dp), DpSize(320.dp, 90.dp)),
        { BatteryWidget() },
        BatteryWidgetOptions(),
        BatteryWidgetOptions(BLUE, BatteryLook.Bar),
        BatteryWidgetOptions(look = BatteryLook.Number),
        *BatteryLook.entries.filter { it.isPicture }.flatMap { listOf(BatteryWidgetOptions(look = it), BatteryWidgetOptions(BLUE, it)) }.toTypedArray(),
    )

    @Test
    fun currentWeather() = draw(
        "current",
        SMALL_SIZES + listOf(DpSize(110.dp, 40.dp), DpSize(150.dp, 170.dp), DpSize(320.dp, 170.dp)),
        { CurrentWeatherWidget() },
        CurrentWeatherOptions(),
        CurrentWeatherOptions(BLUE),
        *WeatherLook.entries.map { CurrentWeatherOptions(look = it, pictures = WeatherPictures.Color) }.toTypedArray(),
    )

    @Test
    fun forecast() = draw(
        "forecast",
        listOf(DpSize(110.dp, 110.dp), DpSize(130.dp, 220.dp), DpSize(200.dp, 90.dp), DpSize(320.dp, 170.dp), DpSize(330.dp, 380.dp)),
        { ForecastWidget() },
        ForecastOptions(),
        ForecastOptions(BLUE, content = ForecastContent.Days),
        ForecastOptions(content = ForecastContent.Hours),
        ForecastOptions(pictures = WeatherPictures.Color),
    )

    @Test
    fun date() = draw(
        "date",
        SMALL_SIZES + listOf(DpSize(150.dp, 170.dp), DpSize(320.dp, 90.dp)),
        { DateWidget() },
        DateWidgetOptions(),
        DateWidgetOptions(BLUE, showWeekday = false),
    )

    @Test
    fun calendar() = draw(
        "calendar",
        SMALL_SIZES + listOf(DpSize(150.dp, 170.dp), DpSize(320.dp, 90.dp), DpSize(320.dp, 170.dp), DpSize(320.dp, 250.dp)),
        { CalendarWidget() },
        *CalendarLook.entries.flatMap { listOf(CalendarOptions(look = it), CalendarOptions(BLUE, it)) }.toTypedArray(),
    )

    private fun draw(name: String, sizes: List<DpSize>, widget: () -> GlanceAppWidget, vararg options: WidgetOptions<*>) {
        // Half size is enough to judge a layout, and much faster to save.
        val density = context.resources.displayMetrics.density / 2
        fun px(dp: Float) = (dp * density).toInt()
        val locale = SystemLocale.current
        val defaultLocale = Locale.getDefault()
        val gap = 12f
        val sheet = Bitmap.createBitmap(
            px(sizes.sumOf { it.width.value.toDouble() }.toFloat() + gap * (sizes.size + 1)),
            px((sizes.maxOf { it.height.value } + gap) * SETTINGS.size + gap),
            Bitmap.Config.ARGB_8888,
        )
        val folder = File(context.filesDir, "sheets").apply { mkdirs() }
        try {
            options.forEachIndexed { index, option ->
                val canvas = Canvas(sheet)
                canvas.drawColor(Color.rgb(90, 110, 130))
                SETTINGS.forEachIndexed { row, setting ->
                    // TextClock formats the actual words and digits with the host process locale.
                    Locale.setDefault(setting.locale)
                    val configured = setting.context()
                    SystemLocale.current = setting.locale
                    var x = gap
                    for ((size, views) in composeAll(sizes) { compose(widget(), option, it, configured) }) {
                        val view: View = views.show(size, configured)
                        onMain {
                            canvas.withTranslation(px(x).toFloat(), px(gap + row * (sizes.maxOf { it.height.value } + gap)).toFloat()) {
                                scale(0.5f, 0.5f)
                                view.draw(this)
                            }
                        }
                        x += size.width.value + gap
                    }
                }
                File(folder, "$name-$index.png").outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        } finally {
            Locale.setDefault(defaultLocale)
            SystemLocale.current = locale
        }
    }

    private class Setting(val dark: Boolean, language: String, val fontScale: Float) {
        val locale: Locale = Locale.forLanguageTag(language)

        fun context(): Context = context.createConfigurationContext(
            Configuration(io.github.hussainhacko_svg.tonal.context.resources.configuration).apply {
                val night = if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
                uiMode = uiMode and Configuration.UI_MODE_NIGHT_MASK.inv() or night
                setLocale(this@Setting.locale)
                fontScale = this@Setting.fontScale
            },
        )
    }

    private companion object {
        val SETTINGS = listOf(
            Setting(dark = false, "en", 1f),
            Setting(dark = true, "ar", 1f),
            Setting(dark = true, "en", 2f),
            Setting(dark = false, "ar", 2f),
        )
        val BLUE = WidgetStyle(
            background = WidgetColor(ColorFamily.Blue, 30),
            accent = WidgetColor(ColorFamily.Yellow, 80),
            font = WidgetFont.Serif,
        )
    }
}
