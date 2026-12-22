package io.github.hussainhacko_svg.tonal

import androidx.datastore.preferences.core.emptyPreferences
import io.github.hussainhacko_svg.tonal.design.WidgetPalette
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetTheme
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import org.junit.Assert.assertEquals
import org.junit.Test

class DigitalClockOptionsTest {
    @Test
    fun survivesStorage() {
        val options = DigitalClockOptions(WidgetStyle(WidgetPalette.Rose, WidgetTheme.Light, 70), showDate = false)
        assertEquals(options, DigitalClockOptions.from(options.toPreferences()))
    }

    @Test
    fun usesDefaultsWhenNothingIsStored() {
        assertEquals(DigitalClockOptions(), DigitalClockOptions.from(emptyPreferences()))
    }

    @Test
    fun opacityStaysReadable() {
        assertEquals(60, WidgetStyle(theme = WidgetTheme.Light, requestedOpacity = 0).opacity)
        assertEquals(90, WidgetStyle(theme = WidgetTheme.Dark, requestedOpacity = 60).opacity)
    }
}
