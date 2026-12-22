package io.github.hussainhacko_svg.tonal

import android.content.Context
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.design.WidgetPalette
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetTheme
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContrastTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun textIsReadableAtTheLowestOpacityOnAnyWallpaper() {
        val failures = buildList {
            for (palette in WidgetPalette.entries) {
                for (theme in listOf(WidgetTheme.Light, WidgetTheme.Dark)) {
                    val colors = palette.colors(theme)
                    val alpha = WidgetStyle.minOpacity(theme) * 255 / 100
                    val container = ColorUtils.setAlphaComponent(context.getColor(colors.container), alpha)
                    for (wallpaper in listOf(Color.BLACK, Color.WHITE)) {
                        val background = ColorUtils.compositeColors(container, wallpaper)
                        val contrast = ColorUtils.calculateContrast(context.getColor(colors.onContainer), background)
                        if (contrast < 4.5) add("$palette $theme on ${Integer.toHexString(wallpaper)}: $contrast")
                    }
                }
            }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
