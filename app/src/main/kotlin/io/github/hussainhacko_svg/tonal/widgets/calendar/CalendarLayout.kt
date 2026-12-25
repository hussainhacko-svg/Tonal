package io.github.hussainhacko_svg.tonal.widgets.calendar

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import java.time.DayOfWeek
import java.time.LocalDate

/** What fits in a widget. The month comes with today beside it, above it, or without it. */
internal enum class Arrangement { TodayBeside, TodayAbove, Month, Week, Today }

internal const val DAYS = 7

/** The most rows a month can need. Used to choose what fits, so that a widget does not change with the month. */
private const val MOST_WEEKS = 6

/** As small as the text of other widgets gets. */
internal val SMALLEST_TEXT = 8.dp

/** Larger numbers would only look clumsy. */
private val LARGEST_TEXT = 24.dp

/** Part of the width that goes to today when it is beside the month. */
internal const val TODAY_WIDTH = 0.34f

/** Part of the height that goes to today when it is above the month. */
internal const val TODAY_HEIGHT = 0.26f

/**
 * The text size at which every day fits in a cell, and in a circle in that cell. [numberWidth] is
 * the width of the widest day, relative to its text size.
 */
internal fun dayTextSize(cell: DpSize, numberWidth: Float): Dp =
    min(min(cell.width, cell.height) * 0.62f, cell.width * 0.9f / numberWidth).coerceAtMost(LARGEST_TEXT)

/** Weekday names are a little smaller than the days. Arabic letters need 1.7 times their size in height. */
internal fun nameTextSize(wanted: Dp, height: Dp): Dp = wanted.coerceAtLeast(SMALLEST_TEXT).coerceAtMost(height / 1.7f)

/** Weekday names, then the [weeks]. */
internal fun monthCell(space: DpSize, weeks: Int) = DpSize(space.width / DAYS, space.height / (weeks + 1))

internal fun titleHeight(space: DpSize): Dp = (space.height * 0.15f).coerceIn(16.dp, 34.dp)

/** The name of the month is left out before the days get hard to read. */
internal fun hasRoomForTitle(space: DpSize, numberWidth: Float): Boolean {
    val rest = DpSize(space.width, space.height - titleHeight(space))
    return dayTextSize(monthCell(rest, MOST_WEEKS), numberWidth) >= 10.dp
}

internal fun arrangement(look: CalendarLook, space: DpSize, numberWidth: Float): Arrangement {
    fun fitsMonth(width: Dp, height: Dp) =
        dayTextSize(monthCell(DpSize(width, height), MOST_WEEKS), numberWidth) >= SMALLEST_TEXT
    return when {
        look == CalendarLook.Split && space.width > space.height * 1.15f && fitsMonth(space.width * (1 - TODAY_WIDTH), space.height) ->
            Arrangement.TodayBeside
        look == CalendarLook.Split && fitsMonth(space.width, space.height * (1 - TODAY_HEIGHT)) -> Arrangement.TodayAbove
        look != CalendarLook.Week && fitsMonth(space.width, space.height) -> Arrangement.Month
        space.width >= 15.dp * DAYS && space.height >= 30.dp -> Arrangement.Week
        else -> Arrangement.Today
    }
}

/** The days of a month in weeks, with null before the first and after the last. */
internal fun monthWeeks(date: LocalDate, firstDay: DayOfWeek): List<List<Int?>> {
    val before = (date.withDayOfMonth(1).dayOfWeek.value - firstDay.value + DAYS) % DAYS
    val days = List<Int?>(before) { null } + (1..date.lengthOfMonth())
    return days.chunked(DAYS).map { week -> week + List(DAYS - week.size) { null } }
}

internal fun weekOf(date: LocalDate, firstDay: DayOfWeek): List<LocalDate> {
    val first = date.minusDays(((date.dayOfWeek.value - firstDay.value + DAYS) % DAYS).toLong())
    return List(DAYS) { first.plusDays(it.toLong()) }
}
