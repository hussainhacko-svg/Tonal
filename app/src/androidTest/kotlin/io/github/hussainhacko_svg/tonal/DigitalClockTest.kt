package io.github.hussainhacko_svg.tonal

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.widget.TextClock
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalLook
import io.github.hussainhacko_svg.tonal.widgets.clock.WIDE
import io.github.hussainhacko_svg.tonal.widgets.clock.dateFields
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DigitalClockTest {
    /** Also proves that this Android version accepts every styling call. */
    @Test
    fun textFitsAtEverySizeInEveryStyle() {
        val problems = problemsInEveryStyle(::DigitalClock, DigitalClockOptions(), SIZES) { root, size ->
            val time = listOfNotNull(root.clockIn(R.id.clock_time)!!.clipping())
            val hasDate = root.findViewById<View>(R.id.clock_date).visibility == View.VISIBLE
            time + if (hasDate) root.dateClipping(R.id.clock_date, dateFields(size.width >= WIDE)) else emptyList()
        }
        assertTrue(problems.take(20).joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun standardFitsWhenSmall() = assertLookFits(DigitalLook.Standard)

    @Test
    fun stackedFits() = assertLookFits(DigitalLook.Stacked)

    @Test
    fun largeHoursFit() = assertLookFits(DigitalLook.LargeHours)

    @Test
    fun tilesFit() = assertLookFits(DigitalLook.Tiles)

    private fun assertLookFits(look: DigitalLook) {
        val problems = problemsInEveryStyle(::DigitalClock, DigitalClockOptions(look = look), SMALL_SIZES + SIZES, EXTREME_STYLES) { root, size ->
            val parts = listOf(R.id.clock_hour, R.id.clock_minute).filter { root.findViewById<View>(it) != null }
            val time = if (parts.isEmpty()) listOfNotNull(root.clockIn(R.id.clock_time)!!.clipping()) else parts.flatMap { root.clockIn(it)!!.clippingOf(listOf("00", "٠٠")) }
            val hasDate = root.findViewById<View>(R.id.clock_date).visibility == View.VISIBLE
            time + if (hasDate) root.dateClipping(R.id.clock_date, dateFields(size.width >= WIDE)) else emptyList()
        }
        assertTrue(problems.take(20).joinToString("\n"), problems.isEmpty())
    }

    /** Arabic is read from the right, but hours still come first from the left. */
    @Test
    fun hoursStayLeftOfMinutes() {
        val arabic = context.withLocale(Locale.forLanguageTag("ar"))
        for (look in listOf(DigitalLook.LargeHours, DigitalLook.Tiles)) {
            val size = DpSize(320.dp, 100.dp)
            val root = runBlocking { compose(DigitalClock(), DigitalClockOptions(look = look), size, arabic) }.show(size, arabic)
            assertTrue("$look", root.leftOf(R.id.clock_hour) < root.leftOf(R.id.clock_minute))
        }
    }

    @Test
    fun largeHoursFollowThePosition() {
        val english = context.withLocale(Locale.ENGLISH)
        val lefts = WidgetAlignment.entries.map {
            val options = DigitalClockOptions(WidgetStyle(alignment = it), look = DigitalLook.LargeHours)
            val size = DpSize(320.dp, 100.dp)
            runBlocking { compose(DigitalClock(), options, size, english) }.show(size, english).leftOf(R.id.clock_hour)
        }
        // The launcher's language decides which side is the start.
        assertTrue("$lefts", lefts == lefts.sorted() || lefts == lefts.sortedDescending())
        assertEquals("$lefts", 3, lefts.distinct().size)
    }

    @Test
    fun everyFontIsDifferentAndKeepsTheClockSteady() {
        val paints = WidgetFont.entries.associateWith { font ->
            render(SIZES.last(), DigitalClockOptions(WidgetStyle(font = font)))
                .findViewById<View>(R.id.clock_time).findViewById<TextClock>(R.id.styled_text).paint
                .let { Paint(it).apply { textSize = 100f } }
        }
        val shapes = paints.mapValues { (_, paint) ->
            Bitmap.createBitmap(400, 150, Bitmap.Config.ARGB_8888)
                .also { Canvas(it).drawText("12:47", 0f, 120f, paint) }
        }
        val problems = shapes.flatMap { (font, shape) ->
            shapes.filter { it.key > font && it.value.sameAs(shape) }.map { "$font looks like ${it.key}" }
        } + paints.mapNotNull { (font, paint) ->
            val widths = ('0'..'9').map { paint.measureText(it.toString()) }
            "$font digits differ in width: $widths".takeIf { widths.max() - widths.min() >= 1f }
        }
        assertTrue(problems.joinToString("; "), problems.isEmpty())
    }

    @Test
    fun borderColorsOnlyTheEdge() {
        for (corners in WidgetCorners.entries) {
            val style = WidgetStyle(opacity = 0, corners = corners, border = WidgetBorder.Thick)
            val surface = render(DpSize(150.dp, 170.dp), DigitalClockOptions(style)).findViewById<View>(R.id.widget_surface)
            val bitmap = Bitmap.createBitmap(surface.width, surface.height, Bitmap.Config.ARGB_8888)
            surface.draw(Canvas(bitmap))
            assertEquals("$corners middle", 0, Color.alpha(bitmap.getPixel(surface.width / 2, surface.height / 2)))
            assertEquals("$corners edge", 255, Color.alpha(bitmap.getPixel(surface.width / 2, 2)))
        }
    }

    @Test
    fun dateNeedsSpaceAndTheOption() {
        val tall = DpSize(150.dp, 170.dp)
        assertEquals(View.VISIBLE, dateVisibility(tall, showDate = true))
        assertEquals(View.GONE, dateVisibility(tall, showDate = false))
        assertEquals(View.GONE, dateVisibility(DpSize(150.dp, 60.dp), showDate = true))
    }

    private fun dateVisibility(size: DpSize, showDate: Boolean) =
        render(size, DigitalClockOptions(showDate = showDate)).findViewById<View>(R.id.clock_date).visibility

    private fun render(size: DpSize, options: DigitalClockOptions) = render(DigitalClock(), options, size)

    private companion object {
        val SIZES = listOf(
            DpSize(100.dp, 40.dp),
            DpSize(150.dp, 170.dp),
            DpSize(320.dp, 60.dp),
            DpSize(320.dp, 170.dp),
        )
    }
}
