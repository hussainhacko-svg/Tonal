package io.github.hussainhacko_svg.tonal

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import android.widget.TextClock
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.compose
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DigitalClockTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun textFitsAtEverySize() {
        for (size in listOf(DpSize(100.dp, 40.dp), DpSize(150.dp, 170.dp), DpSize(320.dp, 60.dp), DpSize(320.dp, 170.dp))) {
            val root = render(size, DigitalClockOptions())
            for (id in listOf(R.id.clock_time, R.id.clock_date)) {
                val clock = root.findViewById<TextClock>(id)
                if (clock.visibility != View.VISIBLE) continue
                val layout = clock.layout
                assertTrue("$size too tall", layout.height <= clock.height)
                assertTrue("$size too wide", (0 until layout.lineCount).all { layout.getLineWidth(it) <= clock.width })
                assertEquals("$size cut off", clock.text.length, layout.getLineEnd(layout.lineCount - 1))
            }
        }
    }

    @Test
    fun dateNeedsSpaceAndTheOption() {
        val tall = DpSize(150.dp, 170.dp)
        assertEquals(View.VISIBLE, dateVisibility(tall, showDate = true))
        assertEquals(View.GONE, dateVisibility(tall, showDate = false))
        assertEquals(View.GONE, dateVisibility(DpSize(150.dp, 60.dp), showDate = true))
    }

    private fun dateVisibility(size: DpSize, showDate: Boolean) =
        render(size, DigitalClockOptions(showDate = showDate)).findViewById<View>(R.id.clock_date).visibility

    private fun render(size: DpSize, options: DigitalClockOptions): View {
        val views = runBlocking { DigitalClock().compose(context, size = size, state = options.toPreferences()) }
        lateinit var root: FrameLayout
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val density = context.resources.displayMetrics.density
            val width = (size.width.value * density).toInt()
            val height = (size.height.value * density).toInt()
            root = FrameLayout(context)
            root.addView(views.apply(context, root))
            root.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
            )
            root.layout(0, 0, width, height)
        }
        return root
    }
}
