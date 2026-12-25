package io.github.hussainhacko_svg.tonal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.ui.WidgetKind
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun galleryListsEveryWidget() {
        for (kind in WidgetKind.entries) {
            rule.onNodeWithText(text(kind.title)).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun theBarOpensTheOtherScreens() {
        rule.onNodeWithText(text(R.string.my_style)).performClick()
        rule.onNodeWithText(text(R.string.settings_new_widgets_text)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(text(R.string.settings)).performClick()
        rule.onNodeWithText(text(R.string.settings_about)).performScrollTo().assertIsDisplayed()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.onNodeWithText(text(R.string.digital_clock_name)).assertExists()
    }

    private fun text(id: Int) = rule.activity.getString(id)
}
