package io.github.hussainhacko_svg.tonal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.design.Styles
import io.github.hussainhacko_svg.tonal.ui.WidgetKind
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
    fun backFromMyWidgetsReturnsToTheGallery() {
        rule.onNodeWithText(text(R.string.my_widgets)).performClick()
        rule.onNodeWithText(text(R.string.app_name)).assertDoesNotExist()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.onNodeWithText(text(R.string.app_name)).assertExists()
    }

    @Test
    fun savedStylesCanBeNamedDuplicatedAndRenamed() {
        val context = rule.activity
        val name = "Test " + UUID.randomUUID().toString().take(8)
        fun click(id: Int) = rule.onNodeWithText(text(id)).performScrollTo().performClick()
        fun waitFor(value: String) {
            rule.waitUntil(5000) {
                rule.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty() &&
                    (value == text(R.string.name_taken) || rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isEmpty())
            }
        }
        fun submit(value: String, fromKeyboard: Boolean = false) {
            rule.onNode(hasSetTextAction()).performTextReplacement(value)
            if (fromKeyboard) rule.onNode(hasSetTextAction()).performImeAction()
            else rule.onNodeWithText(text(R.string.save)).performClick()
        }
        try {
            rule.onNodeWithText(text(R.string.my_style)).performClick()
            waitFor(text(R.string.saved_styles))
            click(R.string.saved_styles)
            click(R.string.save_current_style)
            rule.onNodeWithText(text(R.string.save)).assertIsNotEnabled()
            submit("   ", fromKeyboard = true)
            rule.onNodeWithText(text(R.string.save)).assertIsNotEnabled()
            submit(name, fromKeyboard = true)
            waitFor(name)
            rule.onNodeWithText(name).performClick()
            click(R.string.duplicate_style)
            submit(name, fromKeyboard = true)
            waitFor(text(R.string.name_taken))
            submit("$name 2")
            waitFor("$name 2")
            click(R.string.rename_style)
            submit("$name 3")
            waitFor("$name 3")
            rule.onNodeWithText("$name 2").assertExists()
            rule.onNodeWithText(name).assertDoesNotExist()
        } finally {
            runBlocking {
                Styles.flow(context).first().entries.filter { it.name.startsWith(name) }.forEach { Styles.delete(context, it.id) }
            }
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
