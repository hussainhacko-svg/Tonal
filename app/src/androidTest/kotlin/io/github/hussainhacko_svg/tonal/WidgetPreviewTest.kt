package io.github.hussainhacko_svg.tonal

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import androidx.glance.LocalSize
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.ui.WidgetConfigScreen
import io.github.hussainhacko_svg.tonal.ui.WidgetPreview
import io.github.hussainhacko_svg.tonal.widgets.TonalWidget
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.delay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private val STEP = intPreferencesKey("step")

@RunWith(AndroidJUnit4::class)
class WidgetPreviewTest {
    @get:Rule
    val rule = createComposeRule()

    /** Dragging a slider changes the options faster than a slow phone can draw them. */
    @Test
    fun thePreviewKeepsUpWhileOptionsKeepChanging() {
        val widget = SlowWidget()
        var step by mutableIntStateOf(0)
        rule.setContent { WidgetPreview(widget, preferencesOf(STEP to step), DpSize(100.dp, 100.dp)) }
        repeat(30) {
            rule.runOnUiThread { step++ }
            rule.waitForIdle()
            Thread.sleep(30)
        }
        val whileChanging = widget.drawn.size
        assertTrue("Only $whileChanging drawings while the options changed", whileChanging >= 3)
        rule.waitUntil(5_000) { widget.drawn.lastOrNull() == 30 }
    }

    /** A widget chooses its layout by its size, so a cut size can preview a different layout. */
    @Test
    fun aLargeWidgetIsPreviewedAtItsOwnSize() {
        var size by mutableStateOf(DpSize(170.dp, 211.dp))
        val widget = SizeWidget()
        rule.setContent {
            WidgetConfigScreen(
                title = R.string.digital_clock_name,
                initial = DigitalClockOptions(),
                readOptions = DigitalClockOptions::from,
                previewSize = size,
                widget = widget,
                onCancel = {},
                onSave = {},
            )
        }
        rule.waitUntil(5_000) { widget.sizes.isNotEmpty() }
        assertEquals(size, widget.sizes.last())
        size = DpSize(390.dp, 420.dp)
        rule.waitForIdle()
        rule.waitUntil(5_000) { widget.sizes.size > 1 }
        assertEquals(size, widget.sizes.last())
    }
}

private class SlowWidget : TonalWidget() {
    val drawn = CopyOnWriteArrayList<Int>()

    override suspend fun content(context: Context, appWidgetId: Int?): @Composable (Preferences) -> Unit {
        delay(120)
        return { drawn += it[STEP] ?: -1 }
    }
}

private class SizeWidget : TonalWidget() {
    val sizes = CopyOnWriteArrayList<DpSize>()

    override suspend fun content(context: Context, appWidgetId: Int?): @Composable (Preferences) -> Unit = {
        sizes += LocalSize.current
    }
}
