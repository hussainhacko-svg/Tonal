package io.github.hussainhacko_svg.tonal

import androidx.datastore.preferences.core.emptyPreferences
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockFace
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockMarkers
import org.junit.Assert.assertEquals
import org.junit.Test

class AnalogClockOptionsTest {
    @Test
    fun everyOptionSurvivesStorage() {
        val options = AnalogClockOptions(
            style = WidgetStyle(font = WidgetFont.Serif),
            face = ClockFace.Clover,
            markers = ClockMarkers.Numbers,
            showSeconds = true,
        )
        assertEquals(options, AnalogClockOptions.from(options.toPreferences()))
    }

    @Test
    fun usesDefaultsWhenNothingIsStored() {
        assertEquals(AnalogClockOptions(), AnalogClockOptions.from(emptyPreferences()))
    }
}
