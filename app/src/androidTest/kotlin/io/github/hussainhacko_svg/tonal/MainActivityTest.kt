package io.github.hussainhacko_svg.tonal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun galleryListsEveryWidget() {
        for (name in listOf(R.string.digital_clock_name, R.string.analog_clock_name, R.string.date_name, R.string.forecast_name, R.string.current_weather_name, R.string.battery_name)) {
            // One category has the same name as its widget.
            val title = hasText(rule.activity.getString(name)) and !isSelectable()
            rule.onNodeWithTag("gallery").performScrollToNode(title)
            rule.onNode(title).assertIsDisplayed()
        }
    }

    @Test
    fun aCategoryShowsOnlyItsWidgets() {
        rule.onNodeWithText(rule.activity.getString(R.string.category_time)).performClick()
        for (name in listOf(R.string.digital_clock_name, R.string.analog_clock_name, R.string.date_name, R.string.calendar_name)) {
            rule.onNodeWithTag("gallery").performScrollToNode(hasText(rule.activity.getString(name)))
        }
        rule.onNodeWithText(rule.activity.getString(R.string.current_weather_name)).assertDoesNotExist()
        rule.onNodeWithText(rule.activity.getString(R.string.forecast_name)).assertDoesNotExist()
    }
}
