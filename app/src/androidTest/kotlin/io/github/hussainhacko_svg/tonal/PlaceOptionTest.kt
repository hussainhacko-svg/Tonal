package io.github.hussainhacko_svg.tonal

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.data.FoundPlace
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.WeatherProvider
import io.github.hussainhacko_svg.tonal.data.WeatherStore
import io.github.hussainhacko_svg.tonal.ui.PlaceOption
import io.github.hussainhacko_svg.tonal.ui.TonalTheme
import io.github.hussainhacko_svg.tonal.widgets.weather.sampleWeather
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class PlaceOptionTest {
    @get:Rule
    val rule = createComposeRule()

    private var chosen: Place? by mutableStateOf(null)

    @After
    fun forget() = runBlocking { WeatherStore(context).keepOnly(emptyList()) }

    @Test
    fun aFoundCityCanBeChosen() {
        show { listOf(FoundPlace(PARIS, "Texas")) }
        rule.onNodeWithTag("city").performTextInput("Par")
        rule.waitUntilExactlyOneExists(hasText("Texas"), TIMEOUT)
        rule.onNodeWithText("Texas").performClick()
        rule.waitForIdle()
        assertEquals(PARIS, chosen)
        rule.onNodeWithText("Paris").assertExists()
    }

    @Test
    fun changingTheQueryImmediatelyRemovesThePreviousResults() {
        show { listOf(FoundPlace(PARIS, "Texas")) }
        rule.onNodeWithTag("city").performTextInput("Par")
        rule.waitUntilExactlyOneExists(hasText("Texas"), TIMEOUT)
        rule.onNodeWithTag("city").performTextReplacement("Cairo")
        rule.onNodeWithText("Texas").assertDoesNotExist()
    }

    @Test
    fun aFailedSearchIsExplained() {
        show { throw IOException("offline") }
        rule.onNodeWithTag("city").performTextInput("Paris")
        rule.waitUntilExactlyOneExists(hasText(context.getString(R.string.place_search_failed)), TIMEOUT)
    }

    @Test
    fun anUnknownCityIsExplained() {
        show { emptyList() }
        rule.onNodeWithTag("city").performTextInput("Zzxq")
        rule.waitUntilExactlyOneExists(hasText(context.getString(R.string.place_not_found)), TIMEOUT)
    }

    private fun show(results: () -> List<FoundPlace>) {
        val provider = object : WeatherProvider {
            override suspend fun forecast(place: Place, now: Long) = sampleWeather(now)

            override suspend fun search(query: String, language: String) = results()
        }
        rule.setContent { TonalTheme { Column { PlaceOption(chosen, provider) { chosen = it } } } }
    }

    private companion object {
        const val TIMEOUT = 5_000L
        val PARIS = Place.at("Paris", 33.66, -95.56)
    }
}
