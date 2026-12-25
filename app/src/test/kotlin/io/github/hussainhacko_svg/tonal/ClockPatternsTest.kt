package io.github.hussainhacko_svg.tonal

import io.github.hussainhacko_svg.tonal.widgets.clock.hourOnly
import io.github.hussainhacko_svg.tonal.widgets.clock.stacked
import io.github.hussainhacko_svg.tonal.widgets.clock.withoutDayPeriod
import org.junit.Assert.assertEquals
import org.junit.Test

class ClockPatternsTest {
    @Test
    fun removesDayPeriodWhereverTheLocalePutsIt() {
        assertEquals("h:mm", withoutDayPeriod("h:mm a"))
        assertEquals("h:mm", withoutDayPeriod("h:mm\u202Fa"))
        assertEquals("h:mm", withoutDayPeriod("ah:mm"))
    }

    @Test
    fun keepsQuotedText() {
        assertEquals("h 'ba' mm", withoutDayPeriod("h 'ba' mm a"))
    }

    @Test
    fun stacksHourAboveMinutes() {
        assertEquals("h\nmm", stacked("h:mm a"))
        assertEquals("HH\nmm", stacked("HH:mm"))
        assertEquals("h\nmm", stacked("ah:mm"))
    }

    @Test
    fun findsTheHour() {
        assertEquals("h", hourOnly("h:mm a"))
        assertEquals("HH", hourOnly("HH:mm"))
    }
}
