package io.github.hussainhacko_svg.tonal

import androidx.datastore.preferences.core.emptyPreferences
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import org.junit.Assert.assertEquals
import org.junit.Test

class DigitalClockOptionsTest {
    @Test
    fun everyOptionSurvivesStorage() {
        val style = WidgetStyle(
            background = WidgetColor(ColorFamily.Red, 30),
            gradient = GradientDirection.Diagonal,
            secondColor = WidgetColor(ColorFamily.Blue, 10),
            opacity = 0,
            adaptsToDark = false,
            font = WidgetFont.Serif,
            text = WidgetColor(ColorFamily.Yellow, 95),
            accent = WidgetColor(ColorFamily.Gray, 90),
            textSize = 60,
            alignment = WidgetAlignment.End,
            corners = WidgetCorners.Full,
            border = WidgetBorder.Thick,
            borderColor = WidgetColor(ColorFamily.Pink, 70),
        )
        val options = DigitalClockOptions(style, showDate = false)
        assertEquals(options, DigitalClockOptions.from(options.toPreferences()))
    }

    @Test
    fun usesDefaultsWhenNothingIsStored() {
        assertEquals(DigitalClockOptions(), DigitalClockOptions.from(emptyPreferences()))
    }
}
