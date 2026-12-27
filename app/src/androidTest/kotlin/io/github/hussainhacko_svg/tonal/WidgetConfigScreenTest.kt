package io.github.hussainhacko_svg.tonal

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.Styles
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.ui.Panel
import io.github.hussainhacko_svg.tonal.ui.TonalTheme
import io.github.hussainhacko_svg.tonal.ui.WidgetConfigScreen
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetConfigScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private var saved: DigitalClockOptions? = null
    private var isCancelled = false

    @Test
    fun pickerAndPasteStayInTheDraftUntilSave() {
        val context = rule.activity
        val name = UUID.randomUUID().toString()
        val before = runBlocking { Styles.flow(context).first().copied }
        val pasted = WidgetStyle(corners = WidgetCorners.Full)
        try {
            runBlocking {
                Styles.save(context, name, WidgetStyle(corners = WidgetCorners.Square))
                Styles.copy(context, pasted)
            }
            show()
            rule.waitUntil(5000) { rule.onAllNodesWithText(text(R.string.saved_styles)).fetchSemanticsNodes().isNotEmpty() }
            open(R.string.saved_styles)
            rule.onNodeWithText(name).performClick()
            open(R.string.tab_shape)
            rule.onNodeWithText(text(R.string.corner_square)).assertIsSelected()
            back()
            rule.waitUntil(5000) { rule.onAllNodesWithText(text(R.string.paste_style)).fetchSemanticsNodes().isNotEmpty() }
            open(R.string.paste_style)
            assertNull(saved)
            rule.onNodeWithText(text(R.string.save)).performClick()
            assertEquals(DigitalClockOptions(pasted), saved)
        } finally {
            runBlocking {
                Styles.copy(context, before)
                Styles.flow(context).first().entries.find { it.name == name }?.let { Styles.delete(context, it.id) }
            }
        }
    }

    @Test
    fun choicesFromSeveralPanelsAreSaved() {
        show()
        open(R.string.tab_background)
        rule.onNodeWithContentDescription(text(R.string.color_pink)).performScrollTo().performClick()
        // The lightest shade is at the start, whichever side that is.
        rule.onNodeWithContentDescription(text(R.string.option_shade)).performTouchInput {
            val isMirrored = context.resources.configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
            down(center)
            moveTo(if (isMirrored) centerRight else centerLeft)
            up()
        }
        rule.onNode(hasStateDescription(text(R.string.color_shade, text(R.string.color_pink), 1))).assertExists()
        rule.onNode(hasText(text(R.string.tab_shape)) and isSelectable()).performClick()
        rule.onNodeWithText(text(R.string.corner_square)).performScrollTo().performClick().assertIsSelected()
        rule.onNodeWithText(text(R.string.save)).performClick()

        val style = checkNotNull(saved).style
        assertEquals(ColorFamily.Pink, style.background.family)
        assertEquals(99, style.background.grade)
        assertEquals(WidgetCorners.Square, style.corners)
    }

    @Test
    fun backClosesThePanelAndThenAsksAboutChanges() {
        show()
        open(R.string.tab_shape)
        rule.onNodeWithText(text(R.string.corner_square)).performScrollTo().performClick()
        back()
        rule.onNodeWithText(text(R.string.use_for_new)).assertExists()
        back()
        rule.onNodeWithText(text(R.string.discard_title)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.keep_editing)).performClick()
        assertTrue(!isCancelled)
        back()
        rule.onNodeWithText(text(R.string.discard)).performClick()
        assertTrue(isCancelled)
        assertNull(saved)
    }

    @Test
    fun leavingWithoutChangesAsksNothing() {
        show()
        back()
        assertTrue(isCancelled)
    }

    private fun show() = rule.setContent {
        TonalTheme {
            WidgetConfigScreen(
                title = R.string.digital_clock_name,
                initial = DigitalClockOptions(),
                readOptions = DigitalClockOptions::from,
                previewSize = DpSize(170.dp, 200.dp),
                widget = DigitalClock(),
                onCancel = { isCancelled = true },
                onSave = { saved = it },
                ownPanels = listOf(Panel.Look),
            )
        }
    }

    private fun open(panel: Int) = rule.onNodeWithText(text(panel)).performScrollTo().performClick()

    private fun back() = rule.onNodeWithContentDescription(text(R.string.back)).performClick()

    private fun text(id: Int, vararg values: Any) = rule.activity.getString(id, *values)
}
