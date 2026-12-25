package io.github.hussainhacko_svg.tonal

import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.weather.PICTURE_CONTRAST
import io.github.hussainhacko_svg.tonal.widgets.weather.pictureColor
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherColorsTest {
    /** Written out here instead of using the widget's own calculation. */
    @Test
    fun picturesAreClearOnEveryBackground() {
        for (background in WidgetColor.GRADES) for (second in WidgetColor.GRADES) for (adapts in listOf(true, false)) for (gradient in GradientDirection.entries) {
            val style = WidgetStyle(
                background = WidgetColor(ColorFamily.Blue, background),
                secondColor = WidgetColor(ColorFamily.Pink, second),
                gradient = gradient,
                adaptsToDark = adapts,
            )
            val behind = listOf(background) + if (gradient == GradientDirection.None) emptyList() else listOf(style.shownSecondColor.grade)
            for (family in ColorFamily.entries) {
                val grade = style.pictureColor(family).grade
                for (it in behind) {
                    assertTrue("$grade on $it in $style", WidgetColor.contrast(grade, it) >= PICTURE_CONTRAST)
                    if (style.swapsInDark) {
                        assertTrue("dark $grade on $it in $style", WidgetColor.contrast(WidgetColor.darkGrade(grade), WidgetColor.darkGrade(it)) >= PICTURE_CONTRAST)
                    }
                }
            }
        }
    }
}
