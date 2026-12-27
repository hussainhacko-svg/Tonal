package io.github.hussainhacko_svg.tonal

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.Styles
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.ui.WidgetKind
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastContent
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.TemperatureUnit
import java.util.UUID
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StyleLibraryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val style = WidgetStyle(
        gradient = GradientDirection.Diagonal, font = WidgetFont.Serif, textSize = 82,
        opacity = 64, adaptsToDark = false, border = WidgetBorder.Thick, corners = WidgetCorners.Full,
    )

    @Test
    fun namesAreUniqueAndCopiesAreIndependent() = runBlocking {
        val name = "نمط " + UUID.randomUUID()
        val library = Styles.flow(context)
        val original = DefaultStyle.flow(context).first()
        try {
            assertEquals(Styles.Result.InvalidName, Styles.save(context, "   ", style))
            val results = listOf("  $name  ", name.uppercase()).map { async { Styles.save(context, it, style) } }.awaitAll()
            assertEquals(setOf(Styles.Result.Saved, Styles.Result.NameTaken), results.toSet())
            val first = library.first().entries.single { it.name.equals(name, ignoreCase = true) }
            assertEquals(style, first.style)
            Styles.save(context, "$name 2", first.style)
            val second = library.first().entries.single { it.name == "$name 2" }
            Styles.update(context, first.id, WidgetStyle())
            assertEquals(Styles.Result.NameTaken, Styles.rename(context, first.id, second.name))
            Styles.rename(context, first.id, "$name 3")
            assertEquals(WidgetStyle(), library.first().entries.single { it.name == "$name 3" }.style)
            DefaultStyle.save(context, second.style)
            Styles.delete(context, second.id)
            assertTrue(!Styles.update(context, second.id, WidgetStyle()))
            assertEquals(Styles.Result.Missing, Styles.rename(context, second.id, name))
            assertTrue(library.first().entries.none { it.id == second.id })
            assertEquals(style, DefaultStyle.flow(context).first())
        } finally {
            DefaultStyle.save(context, original)
            library.first().entries.filter { it.name.startsWith(name, ignoreCase = true) }.forEach { Styles.delete(context, it.id) }
        }
    }

    @Test
    fun pasteOnlyChangesSharedFieldsAcrossAllWidgets() = runBlocking {
        val original = Styles.flow(context).first().copied
        try {
            Styles.copy(context, style)
            val copied = checkNotNull(Styles.flow(context).first().copied)
            assertEquals(style, copied)
            for (kind in WidgetKind.entries) {
                val before = kind.cover()
                val after = before.withStyle(copied)
                assertEquals(style, after.style)
                assertEquals(before, after.withStyle(before.style))
            }
            val forecast = ForecastOptions(
                place = Place.at("Baghdad", 33.3, 44.4), unit = TemperatureUnit.Celsius, content = ForecastContent.Days,
            )
            assertEquals(forecast.copy(style = style), ForecastOptions.from(forecast.withStyle(copied).toPreferences()))
        } finally {
            Styles.copy(context, original)
        }
    }
}
