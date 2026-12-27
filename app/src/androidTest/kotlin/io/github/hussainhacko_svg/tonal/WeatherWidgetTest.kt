package io.github.hussainhacko_svg.tonal

import android.view.View
import android.widget.TextView
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.WeatherRecord
import io.github.hussainhacko_svg.tonal.data.WeatherStore
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastContent
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherCondition
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherLook
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherPictures
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.sampleWeather
import java.text.NumberFormat
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherWidgetTest {
    @After
    fun cleanUp() {
        WeatherWidget.previewsUseSample = true
        runBlocking { WeatherStore(context).keepOnly(emptyList()) }
    }

    @Test
    fun currentWeatherFitsInEveryStyle() =
        assertFits(problemsInEveryStyle(::CurrentWeatherWidget, CurrentWeatherOptions(), CURRENT_SIZES) { root, _ -> root.styledTexts().problems() })

    @Test
    fun oldCurrentWeatherFitsAndShowsItsAgeInEveryStyle() {
        store(oldWeather())
        val options = CurrentWeatherOptions(place = PLACE)
        assertFits(problemsInEveryStyle(::CurrentWeatherWidget, options, CURRENT_SIZES) { root, _ -> root.styledTexts().run { problems() + ageProblem() } })
    }

    @Test
    fun aFailedRefreshInTheFirstHourShowsMinutesInOneCell() {
        val now = System.currentTimeMillis()
        store(WeatherRecord(sampleWeather(now - WeatherRecord.MIN_AGE), failures = 1, failedAt = now))
        val root = render(CurrentWeatherWidget(), CurrentWeatherOptions(place = PLACE), DpSize(64.dp, 90.dp))
        val minutes = context.getString(R.string.age_minutes, NumberFormat.getIntegerInstance(context.resources.configuration.locales[0]).format(30))
        val texts = root.styledTexts().map { it.text.toString() }
        assertTrue(texts.toString(), texts.any { minutes in it })
    }

    @Test
    fun previewShowsOnlyTheChosenPlacesWeather() {
        store(WeatherRecord(sampleWeather(System.currentTimeMillis())))
        val size = DpSize(320.dp, 170.dp)
        fun preview(place: Place): List<String> {
            val options = CurrentWeatherOptions(place = place)
            val views = runBlocking { CurrentWeatherWidget().picture(context, options.toPreferences(), size) }
            return views.show(size).styledTexts().map { it.text.toString() }
        }
        assertTrue(PLACE.name in preview(PLACE))
        assertEquals(listOf(context.getString(R.string.loading)), preview(Place.at("Elsewhere", 0.0, 0.0)))
    }

    @Test
    fun forecastFitsInEveryStyle() {
        for (content in ForecastContent.entries) {
            assertFits(problemsInEveryStyle(::ForecastWidget, ForecastOptions(content = content), FORECAST_SIZES) { root, _ -> root.styledTexts().problems() })
        }
    }

    @Test
    fun oldForecastFitsAndShowsItsAgeInEveryStyle() {
        store(oldWeather())
        val options = ForecastOptions(place = PLACE)
        assertFits(problemsInEveryStyle(::ForecastWidget, options, FORECAST_SIZES) { root, _ -> root.styledTexts().run { problems() + ageProblem() } })
    }

    @Test
    fun standardFitsWhenSmall() = assertLookFits(WeatherLook.Standard)

    @Test
    fun largeTemperatureFits() = assertLookFits(WeatherLook.Temperature)

    @Test
    fun largePictureFits() = assertLookFits(WeatherLook.Picture)

    @Test
    fun cardFits() = assertLookFits(WeatherLook.Card)

    @Test
    fun largePictureFollowsThePosition() {
        val lefts = WidgetAlignment.entries.map {
            render(CurrentWeatherWidget(), CurrentWeatherOptions(WidgetStyle(alignment = it), look = WeatherLook.Picture), DpSize(180.dp, 200.dp)).leftOf(R.id.styled_icon)
        }
        assertEquals("$lefts", 3, lefts.distinct().size)
    }

    @Test
    fun wideLooksFollowThePosition() {
        for (look in WeatherLook.entries - WeatherLook.Standard) {
            val gravities = WidgetAlignment.entries.map { alignment ->
                render(CurrentWeatherWidget(), CurrentWeatherOptions(WidgetStyle(alignment = alignment), look = look), DpSize(320.dp, 170.dp))
                    .styledTexts().maxBy { it.textSize }.gravity
            }
            assertEquals("$look", 3, gravities.distinct().size)
        }
    }

    private fun assertLookFits(look: WeatherLook) {
        val options = CurrentWeatherOptions(look = look, pictures = WeatherPictures.Color)
        assertFits(problemsInEveryStyle(::CurrentWeatherWidget, options, SMALL_SIZES + CURRENT_SIZES, EXTREME_STYLES) { root, _ -> root.styledTexts().problems() })
        store(oldWeather())
        assertFits(problemsInEveryStyle(::CurrentWeatherWidget, options.copy(place = PLACE), SMALL_SIZES + CURRENT_SIZES, EXTREME_STYLES) { root, size ->
            val texts = root.styledTexts()
            val tinyAges = listOf("26h", "26h ago", "٢٦ س", "قبل ٢٦ س")
            val age = if (size.width < 110.dp) listOfNotNull("no age in ${texts.map { it.text }}".takeIf { texts.none { it.text.toString() in tinyAges } }) else texts.ageProblem()
            texts.problems() + age
        })
    }

    @Test
    fun smallForecastFits() {
        for (content in ForecastContent.entries) {
            val sizes = listOf(DpSize(110.dp, 110.dp), DpSize(130.dp, 220.dp), DpSize(269.dp, 117.dp))
            val options = ForecastOptions(content = content, pictures = WeatherPictures.Color)
            assertFits(problemsInEveryStyle(::ForecastWidget, options, sizes, EXTREME_STYLES) { root, _ -> root.styledTexts().problems() })
        }
    }

    @Test
    fun smallWidgetsWithoutWeatherShowSomething() {
        WeatherWidget.previewsUseSample = false
        val states = listOf<Pair<Place?, WeatherRecord?>>(null to null, PLACE to null, PLACE to WeatherRecord(null, failures = 1, failedAt = System.currentTimeMillis()))
        for ((place, record) in states) {
            record?.let(::store)
            assertFits(problemsInEveryStyle(::CurrentWeatherWidget, CurrentWeatherOptions(place = place), SMALL_SIZES, EXTREME_STYLES) { root, _ ->
                val texts = root.styledTexts()
                val hasPicture = root.findViewById<View>(R.id.styled_icon) != null
                texts.mapNotNull { it.clipping() } + listOfNotNull("blank".takeIf { texts.isEmpty() && !hasPicture })
            })
        }
    }

    @Test
    fun missingWeatherIsExplained() {
        WeatherWidget.previewsUseSample = false
        assertEquals(context.getString(R.string.weather_no_place), message(CurrentWeatherOptions()))
        assertEquals(context.getString(R.string.loading), message(CurrentWeatherOptions(place = PLACE)))
        store(WeatherRecord(null, failures = 1, failedAt = System.currentTimeMillis()))
        assertEquals(context.getString(R.string.weather_unavailable), message(CurrentWeatherOptions(place = PLACE)))
    }

    @Test
    fun messagesFitInEveryStyle() {
        WeatherWidget.previewsUseSample = false
        // Always on a single line.
        val loading = TEST_LOCALES.map { context.withLocale(it).getString(R.string.loading) }.toSet()
        val texts = TEST_LOCALES.flatMap { locale ->
            listOf(R.string.weather_no_place, R.string.loading, R.string.weather_unavailable).map(context.withLocale(locale)::getString)
        }
        assertFits(problemsInEveryStyle(::CurrentWeatherWidget, CurrentWeatherOptions(), CURRENT_SIZES) { root, _ -> root.styledTexts().single().run { clippingOf(if (maxLines == 1) texts else texts - loading) } })
    }

    @Test
    fun loadingFitsInEveryStyle() {
        WeatherWidget.previewsUseSample = false
        val options = CurrentWeatherOptions(place = PLACE)
        assertFits(problemsInEveryStyle(::CurrentWeatherWidget, options, CURRENT_SIZES) { root, _ -> root.styledTexts().single().run { listOfNotNull(clipping()) } })
    }

    private fun message(options: CurrentWeatherOptions) =
        render(CurrentWeatherWidget(), options, DpSize(150.dp, 170.dp)).styledTexts().single().text.toString()

    private fun store(record: WeatherRecord) = runBlocking { WeatherStore(context).save(PLACE, record) }

    private fun oldWeather() = WeatherRecord(sampleWeather(System.currentTimeMillis()).run { copy(fetchedAt = fetchedAt - 26 * 60 * 60 * 1000L) })

    /** The age includes a time, and nothing else the widgets show here has a colon in it. */
    private fun List<TextView>.ageProblem(): List<String> =
        listOfNotNull("no age in ${map { it.text }}".takeIf { none { ':' in it.text } })

    /** Tries the longest texts of each kind in place of the ones shown. */
    private fun List<TextView>.problems(): List<String> = flatMap { view ->
        val text = view.text.toString()
        when {
            text.endsWith("°") -> view.clippingOf(listOf("-40°", "108°", "\u061C-٤٠°"))
            text in CONDITIONS -> view.clippingOf(CONDITIONS)
            // Place names can be of any length, so they may be shortened.
            else -> listOfNotNull(view.clipping())
        }
    }

    private fun assertFits(problems: List<String>) = assertTrue(problems.take(20).joinToString("\n"), problems.isEmpty())

    private companion object {
        val PLACE = Place.at("Cairo", 30.0, 31.0)
        val CONDITIONS = TEST_LOCALES.flatMap { locale -> WeatherCondition.entries.map { context.withLocale(locale).getString(it.label) } }
        val CURRENT_SIZES = listOf(DpSize(110.dp, 40.dp), DpSize(150.dp, 90.dp), DpSize(110.dp, 110.dp), DpSize(180.dp, 200.dp), DpSize(320.dp, 170.dp))
        val FORECAST_SIZES = listOf(DpSize(200.dp, 90.dp), DpSize(320.dp, 170.dp), DpSize(320.dp, 220.dp), DpSize(330.dp, 380.dp))
    }
}
