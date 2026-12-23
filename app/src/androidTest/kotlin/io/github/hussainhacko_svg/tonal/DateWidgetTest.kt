package io.github.hussainhacko_svg.tonal

import android.view.View
import android.widget.TextClock
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidget
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.date.dateLines
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DateWidgetTest {
    @Test
    fun everyDateFitsWithTheWeekday() = assertEveryDateFits(showWeekday = true)

    @Test
    fun everyDateFitsWithoutTheWeekday() = assertEveryDateFits(showWeekday = false)

    private fun assertEveryDateFits(showWeekday: Boolean) {
        val options = DateWidgetOptions(showWeekday = showWeekday)
        val problems = problemsInEveryStyle(::DateWidget, options, SIZES) { root, size ->
            // With unlimited height, this gives the fields each line would have; the widget decides what to show.
            val lines = dateLines(size, 1000.dp, showWeekday)
            listOf(R.id.date_top to lines.top, R.id.date_main to lines.main, R.id.date_bottom to lines.bottom)
                .filter { (slot, _) -> root.findViewById<View>(slot).visibility == View.VISIBLE }
                .flatMap { (slot, fields) -> root.dateClipping(slot, fields!!) }
        }
        assertTrue(problems.take(20).joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun talkBackReadsTheFullDateOnce() {
        for (size in SIZES) {
            val root = render(DateWidget(), DateWidgetOptions(showWeekday = false), size)
            val spoken = root.findViewById<TextClock>(R.id.spoken_text).format12Hour.toString()
            assertTrue("$size reads $spoken", "EEEE" in spoken && "MMMM" in spoken && 'd' in spoken)
            assertFalse("visible text read too", root.clockIn(R.id.date_main)!!.isImportantForAccessibility)
        }
    }

    private companion object {
        val SIZES = listOf(
            DpSize(40.dp, 40.dp),
            DpSize(70.dp, 90.dp),
            DpSize(70.dp, 200.dp),
            DpSize(120.dp, 40.dp),
            DpSize(180.dp, 90.dp),
            DpSize(150.dp, 170.dp),
            DpSize(320.dp, 170.dp),
        )
    }
}
