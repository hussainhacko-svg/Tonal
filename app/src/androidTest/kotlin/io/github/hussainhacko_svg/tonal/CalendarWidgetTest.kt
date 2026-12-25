package io.github.hussainhacko_svg.tonal

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.widgets.SystemLocale
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarLook
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarOptions
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarWidget
import io.github.hussainhacko_svg.tonal.widgets.calendar.FirstDay
import io.github.hussainhacko_svg.tonal.widgets.calendar.Today
import java.time.LocalDate
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalendarWidgetTest {
    private val realRead = Today.read
    private val realLocale = SystemLocale.current

    @After
    fun useTheRealDateAgain() {
        Today.read = realRead
        SystemLocale.current = realLocale
    }

    @Test
    fun monthFits() = assertFits(CalendarLook.Month)

    @Test
    fun todayAndMonthFit() = assertFits(CalendarLook.Split)

    @Test
    fun tilesFit() = assertFits(CalendarLook.Tiles)

    @Test
    fun weekFits() = assertFits(CalendarLook.Week)

    @Test
    fun dotsFit() = assertFits(CalendarLook.Dots)

    /** Six weeks, on a Monday and a Wednesday, whose names are long in one of the languages. */
    private fun assertFits(look: CalendarLook) {
        for ((locale, date) in listOf(Locale.ENGLISH to LocalDate.of(2026, 8, 26), Locale.forLanguageTag("ar") to LocalDate.of(2026, 8, 31))) {
            SystemLocale.current = locale
            Today.read = { date }
            val options = CalendarOptions(look = look, firstDay = FirstDay.Monday)
            val problems = problemsInEveryStyle(::CalendarWidget, options, SMALL_SIZES + SIZES, EXTREME_STYLES) { root, _ ->
                val texts = root.styledTexts().filter { it.text.isNotEmpty() }
                texts.mapNotNull { it.clipping() } + texts.filter { it.textSize < 7.5f * it.resources.displayMetrics.density }.map { "'${it.text}' is tiny" }
            }
            assertTrue("$locale\n" + problems.take(20).joinToString("\n"), problems.isEmpty())
        }
    }

    @Test
    fun onlyTodayIsMarkedAndAllDaysHaveOneSize() {
        SystemLocale.current = Locale.ENGLISH
        for (day in listOf(1, 9, 31)) {
            Today.read = { LocalDate.of(2026, 8, day) }
            val root = render(CalendarWidget(), CalendarOptions(), DpSize(320.dp, 250.dp))
            val days = root.styledTexts().filter { it.id == R.id.calendar_text && it.text.toString().toIntOrNull() != null }
            assertEquals((1..31).map { "$it" }, days.map { it.text.toString() })
            assertEquals(1, days.map { it.textSize }.distinct().size)
            assertEquals(listOf("$day"), days.filter { it.isMarked() }.map { it.text.toString() })
        }
    }

    @Test
    fun aNewDayMovesTheMark() {
        SystemLocale.current = Locale.ENGLISH
        val widget = CalendarWidget()
        val marked = listOf(LocalDate.of(2026, 12, 31), LocalDate.of(2027, 1, 1)).map { date ->
            Today.read = { date }
            val texts = render(widget, CalendarOptions(), DpSize(320.dp, 250.dp)).styledTexts()
            texts.first().text.toString() to texts.single { it.id == R.id.calendar_text && it.isMarked() }.text.toString()
        }
        assertEquals(listOf("December 2026" to "31", "January 2027" to "1"), marked)
    }

    private fun TextView.isMarked() = (parent as ViewGroup).findViewById<View>(R.id.calendar_shape).visibility == View.VISIBLE

    private companion object {
        val SIZES = listOf(
            DpSize(110.dp, 110.dp),
            DpSize(120.dp, 40.dp),
            DpSize(150.dp, 170.dp),
            DpSize(320.dp, 90.dp),
            DpSize(320.dp, 170.dp),
            DpSize(320.dp, 250.dp),
            DpSize(400.dp, 400.dp),
        )
    }
}
