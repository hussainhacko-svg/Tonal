package io.github.hussainhacko_svg.tonal

import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetStyleTest {
    private fun color(grade: Int) = WidgetColor(ColorFamily.Blue, grade)

    /** Every background, second color and text color a person could pick, in any order. */
    private val allStyles = WidgetColor.GRADES.flatMap { background ->
        WidgetColor.GRADES.flatMap { second ->
            GradientDirection.entries.take(2).flatMap { gradient ->
                (WidgetColor.GRADES + null).map { text ->
                    WidgetStyle(
                        background = color(background),
                        gradient = gradient,
                        secondColor = color(second),
                        text = text?.let(::color),
                        accent = text?.let(::color),
                    )
                }
            }
        }
    }

    @Test
    fun shownTextIsAlwaysReadable() {
        for (style in allStyles) {
            val backgrounds = listOfNotNull(
                style.background.grade,
                style.shownSecondColor.grade.takeIf { style.gradient != GradientDirection.None },
            )
            for (text in listOf(style.shownText.grade, style.shownAccent.grade)) {
                for (background in backgrounds) {
                    assertTrue("$style", WidgetColor.isReadable(text, background))
                    if (style.swapsInDark) {
                        val dark = WidgetColor.darkGrade(text) to WidgetColor.darkGrade(background)
                        assertTrue("$style in dark mode", WidgetColor.isReadable(dark.first, dark.second))
                    }
                }
            }
        }
    }

    @Test
    fun textIsReadableOnPanels() {
        for (style in allStyles.flatMap { listOf(it, it.copy(opacity = 0)) }) {
            for (text in listOf(style.shownText.grade, style.shownAccent.grade)) {
                assertTrue("$style", WidgetColor.isReadable(text, style.panel.grade))
                if (style.swapsInDark) {
                    val dark = WidgetColor.darkGrade(text) to WidgetColor.darkGrade(style.panel.grade)
                    assertTrue("$style in dark mode", WidgetColor.isReadable(dark.first, dark.second))
                }
            }
        }
    }

    @Test
    fun textIsReadableOnTheAccentColor() {
        for (style in allStyles.flatMap { listOf(it, it.copy(opacity = 0)) }) {
            val pair = style.shownAccent.grade to style.onAccent.grade
            assertTrue("$style", WidgetColor.isReadable(pair.first, pair.second))
            if (style.swapsInDark) {
                assertTrue("$style in dark mode", WidgetColor.isReadable(WidgetColor.darkGrade(pair.first), WidgetColor.darkGrade(pair.second)))
            }
        }
    }

    @Test
    fun everyBackgroundOffersSeveralTextGrades() {
        for (style in allStyles) assertTrue("$style", style.textGrades.isNotEmpty())
    }

    @Test
    fun clearBackgroundLeavesTheTextColorFree() {
        val clear = WidgetStyle(background = color(90), opacity = 0)
        assertEquals(WidgetColor.GRADES, clear.textGrades)
        assertEquals(99, clear.shownText.grade)
        assertEquals(color(80), clear.copy(text = color(80)).shownText)
        assertFalse(clear.swapsInDark)
        assertTrue(clear.dependsOnWallpaper)
    }

    @Test
    fun wallpaperResourcesMatchTheCode() {
        val day = wallpaperColors("values")
        val night = wallpaperColors("values-night")
        for (family in listOf("primary", "secondary", "tertiary")) {
            for (grade in WidgetColor.GRADES) {
                val swapped = day.getValue("wallpaper_${family}_${WidgetColor.darkGrade(grade)}")
                assertEquals(swapped, night.getValue("wallpaper_${family}_$grade"))
            }
        }
    }

    private fun wallpaperColors(folder: String): Map<String, String> =
        Regex("""<color name="(\w+)">(.+)</color>""")
            .findAll(File("src/main/res/$folder/wallpaper_colors.xml").readText())
            .associate { it.groupValues[1] to it.groupValues[2] }
}
