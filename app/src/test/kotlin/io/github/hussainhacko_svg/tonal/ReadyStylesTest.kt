package io.github.hussainhacko_svg.tonal

import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.ui.WidgetKind
import io.github.hussainhacko_svg.tonal.ui.backdropGrade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadyStylesTest {
    @Test
    fun everyWidgetHasEightDifferentStyles() {
        for (kind in WidgetKind.entries) {
            val presets = kind.presets(WidgetStyle())
            assertEquals("$kind", 8, presets.map { it.options }.distinct().size)
            assertEquals("$kind", 8, presets.map { it.name }.distinct().size)
        }
    }

    @Test
    fun theFirstStyleIsTheOneNewWidgetsStartWith() {
        val style = WidgetStyle(WidgetColor(ColorFamily.Purple, 30))
        for (kind in WidgetKind.entries) assertEquals("$kind", style, kind.presets(style).first().options.style)
    }

    @Test
    fun theAreaBehindAPreviewDiffersFromTheWidget() {
        for (grade in WidgetColor.GRADES) {
            for (isDark in listOf(false, true)) {
                val style = WidgetStyle(WidgetColor(ColorFamily.Gray, grade), adaptsToDark = false)
                assertTrue("$grade $isDark", kotlin.math.abs(style.backdropGrade(isDark) - grade) >= 10)
                assertTrue(style.backdropGrade(isDark) in WidgetColor.GRADES)
            }
        }
    }
}
