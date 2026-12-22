package io.github.hussainhacko_svg.tonal

import android.content.Context
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Checks that the real colors, including the wallpaper's, are as readable as their grades promise. */
@RunWith(AndroidJUnit4::class)
class ContrastTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun gradesOfferedForTextAreReadableInEveryColor() {
        val colors = ColorFamily.entries.flatMap { family -> WidgetColor.GRADES.map { WidgetColor(family, it) } }
            .associateWith { it.toArgb(context) }
        val failures = colors.flatMap { (background, backgroundArgb) ->
            colors.filterKeys { WidgetColor.isReadable(it.grade, background.grade) }
                .mapValues { ColorUtils.calculateContrast(it.value, backgroundArgb) }
                .filterValues { it < 4.4 }
                .map { "${it.key} on $background: ${it.value}" }
        }
        assertTrue(failures.take(20).joinToString("\n"), failures.isEmpty())
    }
}
