package io.github.hussainhacko_svg.tonal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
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
        for (name in listOf(R.string.digital_clock_name, R.string.date_name)) {
            rule.onNodeWithText(rule.activity.getString(name)).performScrollTo().assertIsDisplayed()
        }
    }
}
