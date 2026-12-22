package io.github.hussainhacko_svg.tonal.widgets.date

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

private val WIDE = 120.dp
private val TALL = 120.dp

/** The least height for a smaller line. Arabic needs the most, about 14 dp at the smallest text size. */
private val SMALL_LINE = 14.dp

/** The fields on each line of the widget, for getBestDateTimePattern. Null leaves the line out. */
internal data class DateLines(val top: String?, val main: String, val bottom: String?)

/**
 * Chooses the lines for a widget of this [size]. [textHeight] is what padding and text size leave
 * for all lines together; smaller lines that would not be readable in it are left out.
 */
internal fun dateLines(size: DpSize, textHeight: Dp, showWeekday: Boolean): DateLines {
    val wide = size.width >= WIDE
    val tall = size.height >= TALL
    // The main line is twice as high as the others.
    val smallLines = (textHeight / SMALL_LINE).toInt() - 2
    val weekday = (if (wide) "EEEE" else "EEE").takeIf { showWeekday && smallLines >= 1 }
    val hasMonth = smallLines >= if (showWeekday) 2 else 1
    return when {
        wide && !tall -> DateLines(top = weekday, main = "dMMM", bottom = null)
        // Without the weekday, even the smallest size has room for the month.
        hasMonth && (tall || !showWeekday) -> DateLines(top = weekday, main = "d", bottom = if (wide) "LLLL" else "LLL")
        else -> DateLines(top = weekday, main = "d", bottom = null)
    }
}
