package io.github.hussainhacko_svg.tonal

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.widgets.calendar.Arrangement
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarLook
import io.github.hussainhacko_svg.tonal.widgets.calendar.arrangement
import io.github.hussainhacko_svg.tonal.widgets.calendar.monthWeeks
import io.github.hussainhacko_svg.tonal.widgets.calendar.weekOf
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarLayoutTest {
    private val firstDays = listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY)

    @Test
    fun everyDayIsBelowItsWeekday() {
        for (month in 0L..47L) {
            val date = LocalDate.of(2026, 1, 1).plusMonths(month)
            for (firstDay in firstDays) {
                val weeks = monthWeeks(date, firstDay)
                assertEquals((1..date.lengthOfMonth()).toList(), weeks.flatten().filterNotNull())
                for (week in weeks) {
                    assertEquals(7, week.size)
                    week.forEachIndexed { column, day ->
                        if (day != null) assertEquals(firstDay.plus(column.toLong()), date.withDayOfMonth(day).dayOfWeek)
                    }
                }
            }
        }
    }

    @Test
    fun monthsNeedFourToSixWeeks() {
        assertEquals(4, monthWeeks(LocalDate.of(2026, 2, 10), DayOfWeek.SUNDAY).size)
        assertEquals(5, monthWeeks(LocalDate.of(2026, 12, 25), DayOfWeek.SUNDAY).size)
        assertEquals(6, monthWeeks(LocalDate.of(2026, 8, 31), DayOfWeek.MONDAY).size)
    }

    @Test
    fun weekContainsTheDateAndCrossesYears() {
        val date = LocalDate.of(2027, 1, 1)
        for (firstDay in firstDays) {
            val week = weekOf(date, firstDay)
            assertEquals(firstDay, week.first().dayOfWeek)
            assertEquals(1, week.count { it == date })
        }
        assertEquals(LocalDate.of(2026, 12, 28), weekOf(date, DayOfWeek.MONDAY).first())
    }

    @Test
    fun smallerWidgetsShowLess() {
        fun at(look: CalendarLook, width: Int, height: Int) = arrangement(look, DpSize(width.dp, height.dp), 1.2f)
        assertEquals(Arrangement.Month, at(CalendarLook.Month, 320, 250))
        assertEquals(Arrangement.Month, at(CalendarLook.Tiles, 150, 190))
        assertEquals(Arrangement.Week, at(CalendarLook.Month, 320, 60))
        assertEquals(Arrangement.Week, at(CalendarLook.Week, 320, 250))
        assertEquals(Arrangement.Today, at(CalendarLook.Dots, 45, 90))
        assertEquals(Arrangement.TodayBeside, at(CalendarLook.Split, 320, 220))
        assertEquals(Arrangement.TodayAbove, at(CalendarLook.Split, 180, 210))
    }
}
