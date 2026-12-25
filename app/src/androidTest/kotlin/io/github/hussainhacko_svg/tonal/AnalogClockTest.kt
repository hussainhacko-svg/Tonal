package io.github.hussainhacko_svg.tonal

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClock
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockFace
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockHands
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockMarkers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnalogClockTest {
    /** Also proves that this Android version accepts every styling call. */
    @Test
    fun numbersFitAndTheDialIsSquareInEveryStyle() {
        val options = AnalogClockOptions(markers = ClockMarkers.Numbers, showSeconds = true)
        val problems = problemsInEveryStyle(::AnalogClock, options, SIZES) { root, _ ->
            val clock = root.findViewById<View>(R.id.analog_clock)
            NUMBERS.mapNotNull { root.textIn(it)?.clipping() } +
                listOfNotNull("dial is ${clock.width} x ${clock.height}".takeIf { clock.width - clock.height !in -1..1 })
        }
        assertTrue(problems.take(20).joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun everyFaceAndMarkerLooksDifferent() {
        val options = ClockFace.entries.map { AnalogClockOptions(face = it) } +
            ClockMarkers.entries.map { AnalogClockOptions(face = ClockFace.Circle, markers = it) } +
            ClockHands.entries.map { AnalogClockOptions(hands = it) } +
            AnalogClockOptions(showSeconds = true)
        val drawings = options.distinct().map { it to drawing(it) }
        val same = drawings.flatMap { (first, drawing) ->
            drawings.filter { (second, other) -> second !== first && other.sameAs(drawing) }.map { "$first looks like ${it.first}" }
        }
        assertTrue(same.joinToString("\n"), same.isEmpty())
    }

    @Test
    fun everythingDrawsAtOneCell() {
        val cases = SMALL_SIZES.flatMap { size ->
            ClockFace.entries.flatMap { face ->
                ClockHands.entries.zip(ClockMarkers.entries).map { (hands, markers) -> size to AnalogClockOptions(face = face, hands = hands, markers = markers) }
            }
        }
        for ((case, views) in composeAll(cases) { (size, options) -> compose(AnalogClock(), options, size) }) {
            val clock = views.show(case.first).findViewById<View>(R.id.analog_clock)
            assertTrue("$case is ${clock.width} x ${clock.height}", clock.width >= 20 && clock.width - clock.height in -1..1)
        }
    }

    @Test
    fun numbersNeedALargeEnoughDial() {
        fun visibility(size: DpSize) = render(AnalogClock(), AnalogClockOptions(markers = ClockMarkers.Numbers), size)
            .findViewById<View>(R.id.analog_numbers).visibility
        assertEquals(View.GONE, visibility(DpSize(70.dp, 70.dp)))
        assertEquals(View.VISIBLE, visibility(DpSize(110.dp, 110.dp)))
    }

    /** AnalogClock never enlarges its drawings, so they must be big enough for a large widget. */
    @Test
    fun handsFillALargeDial() {
        val clock = render(AnalogClock(), AnalogClockOptions(markers = ClockMarkers.Dots), DpSize(400.dp, 400.dp))
            .findViewById<View>(R.id.analog_clock)
        val bitmap = Bitmap.createBitmap(clock.width, clock.height, Bitmap.Config.ARGB_8888)
        clock.draw(Canvas(bitmap))
        // The dot at 12 o'clock is 12% from the top.
        assertEquals(255, Color.alpha(bitmap.getPixel(clock.width / 2, clock.height * 12 / 100)))
    }

    private fun drawing(options: AnalogClockOptions): Bitmap {
        val root = render(AnalogClock(), options, DpSize(150.dp, 150.dp))
        return Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
    }

    private companion object {
        val NUMBERS = listOf(R.id.analog_12, R.id.analog_3, R.id.analog_6, R.id.analog_9)
        val SIZES = listOf(DpSize(70.dp, 70.dp), DpSize(108.dp, 108.dp), DpSize(150.dp, 170.dp), DpSize(320.dp, 170.dp), DpSize(330.dp, 380.dp))
    }
}
