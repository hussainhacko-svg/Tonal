package io.github.hussainhacko_svg.tonal

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.widget.FrameLayout
import android.widget.TextClock
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.compose
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.ui.asLauncher
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DigitalClockTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    /** Also proves that this Android version accepts every styling call. */
    @Test
    fun textFitsAtEverySizeInEveryStyle() {
        val styles = WidgetFont.entries.map { WidgetStyle(font = it) } +
            WidgetFont.entries.map { WidgetStyle(font = it, textSize = WidgetStyle.MIN_TEXT_SIZE) } +
            WidgetCorners.entries.map { WidgetStyle(corners = it, border = WidgetBorder.Thick) } +
            WidgetAlignment.entries.map { WidgetStyle(alignment = it, gradient = GradientDirection.Diagonal, opacity = 0) }
        for (style in styles) {
            for (size in SIZES) {
                val root = render(size, DigitalClockOptions(style))
                for (slot in listOf(R.id.clock_time, R.id.clock_date)) {
                    val clock = root.findViewById<View>(slot).findViewById<TextClock>(R.id.styled_text) ?: continue
                    val layout = clock.layout
                    val case = "$size $style"
                    assertTrue("$case too tall: ${layout.height} > ${clock.height}", layout.height <= clock.height)
                    assertTrue("$case too wide", (0 until layout.lineCount).all { layout.getLineWidth(it) <= clock.width })
                    assertEquals("$case cut off", clock.text.length, layout.getLineEnd(layout.lineCount - 1))
                }
            }
        }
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

    private fun render(size: DpSize, options: DigitalClockOptions): View {
        val views = runBlocking { DigitalClock().compose(context, size = size, state = options.toPreferences()) }
        lateinit var root: FrameLayout
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val density = context.resources.displayMetrics.density
            val width = (size.width.value * density).toInt()
            val height = (size.height.value * density).toInt()
            root = FrameLayout(context)
            root.addView(views.apply(context.asLauncher(), root))
            root.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
            )
            root.layout(0, 0, width, height)
        }
        return root
    }

    private companion object {
        val SIZES = listOf(
            DpSize(100.dp, 40.dp),
            DpSize(150.dp, 170.dp),
            DpSize(320.dp, 60.dp),
            DpSize(320.dp, 170.dp),
        )
    }
}
