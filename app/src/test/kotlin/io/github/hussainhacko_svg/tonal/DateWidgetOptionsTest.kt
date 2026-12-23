package io.github.hussainhacko_svg.tonal

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.emptyPreferences
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.date.DateLines
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.date.dateLines
import org.junit.Assert.assertEquals
import org.junit.Test

class DateWidgetOptionsTest {
    @Test
    fun optionsSurviveStorage() {
        val options = DateWidgetOptions(WidgetStyle(alignment = WidgetAlignment.End), showWeekday = false)
        assertEquals(options, DateWidgetOptions.from(options.toPreferences()))
    }

    @Test
    fun usesDefaultsWhenNothingIsStored() {
        assertEquals(DateWidgetOptions(), DateWidgetOptions.from(emptyPreferences()))
    }

    @Test
    fun showsMoreWhenThereIsRoom() {
        assertEquals(DateLines("EEE", "d", null), dateLines(DpSize(70.dp, 90.dp), 80.dp, showWeekday = true))
        assertEquals(DateLines("EEEE", "dMMM", null), dateLines(DpSize(180.dp, 90.dp), 80.dp, showWeekday = true))
        assertEquals(DateLines("EEEE", "d", "LLLL"), dateLines(DpSize(180.dp, 180.dp), 80.dp, showWeekday = true))
    }

    @Test
    fun monthReplacesAHiddenWeekday() {
        assertEquals(DateLines(null, "d", "LLL"), dateLines(DpSize(70.dp, 90.dp), 80.dp, showWeekday = false))
    }

    @Test
    fun leavesOutLinesThatWouldBeTooSmall() {
        val tall = DpSize(180.dp, 180.dp)
        assertEquals(DateLines("EEEE", "d", null), dateLines(tall, 50.dp, showWeekday = true))
        assertEquals(DateLines(null, "d", null), dateLines(tall, 30.dp, showWeekday = true))
        assertEquals(DateLines(null, "dMMM", null), dateLines(DpSize(180.dp, 40.dp), 30.dp, showWeekday = true))
    }
}
