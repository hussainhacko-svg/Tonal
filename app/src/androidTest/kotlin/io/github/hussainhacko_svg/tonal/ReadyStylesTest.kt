package io.github.hussainhacko_svg.tonal

import android.content.Intent
import android.graphics.Bitmap
import android.os.Parcel
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import android.view.ViewGroup
import androidx.core.view.drawToBitmap
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.hussainhacko_svg.tonal.design.ColorFamily
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.ui.WidgetKind
import io.github.hussainhacko_svg.tonal.ui.addedIntent
import io.github.hussainhacko_svg.tonal.ui.asLauncher
import io.github.hussainhacko_svg.tonal.ui.writeTo
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReadyStylesTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun twoPendingPlacementsOfOneKindKeepSeparateCallbacks() {
        val kind = WidgetKind.CurrentWeather
        val styles = kind.presets(WidgetStyle())
        val first = addedIntent(context, kind, styles.first().options)
        val second = addedIntent(context, kind, styles.last().options)
        assertFalse(first.filterEquals(second))
    }

    /** The launcher sends the intent back from another process, so it goes through a parcel here. */
    @Test
    fun optionsSurviveTheTripThroughTheLauncher() {
        for (kind in WidgetKind.entries) {
            for (preset in kind.presets(WidgetStyle())) {
                val parcel = Parcel.obtain()
                addedIntent(context, kind, preset.options).writeToParcel(parcel, 0)
                parcel.setDataPosition(0)
                val received = Intent.CREATOR.createFromParcel(parcel)
                parcel.recycle()

                val stored = mutablePreferencesOf()
                checkNotNull(received.getBundleExtra("options")).writeTo(stored)
                assertEquals("$kind", preset.options.toPreferences().asMap(), stored.asMap())
            }
        }
    }

    @Test
    fun aPlaceThatWasAlreadyChosenIsKept() {
        val place = stringPreferencesKey("place_name")
        val stored = mutablePreferencesOf(place to "Cairo")
        val options = WidgetKind.CurrentWeather.presets(WidgetStyle())[1].options
        checkNotNull(addedIntent(context, WidgetKind.CurrentWeather, options).getBundleExtra("options")).writeTo(stored)
        assertEquals("Cairo", stored[place])
    }

    /** A new widget may already have the default style when the launcher reports it. */
    @Test
    fun nothingOfAnEarlierStyleIsLeft() {
        val color = WidgetColor(ColorFamily.Red, 40)
        val earlier = WidgetStyle(
            background = color,
            gradient = GradientDirection.entries.last(),
            secondColor = color,
            opacity = 40,
            adaptsToDark = false,
            font = WidgetFont.Serif,
            text = color,
            accent = color,
            textSize = 60,
            alignment = WidgetAlignment.End,
            corners = WidgetCorners.entries.last(),
            border = WidgetBorder.entries.last(),
            borderColor = color,
        )
        for (kind in WidgetKind.entries) {
            for (preset in kind.presets(WidgetStyle())) {
                val stored = mutablePreferencesOf().also(earlier::writeTo)
                checkNotNull(addedIntent(context, kind, preset.options).getBundleExtra("options")).writeTo(stored)
                assertEquals("$kind", preset.options.toPreferences().asMap(), stored.asMap())
            }
        }
    }

    /** The app draws its pictures in a faster way than launchers' widgets, which must not show. */
    @Test
    fun picturesLookLikeTheWidget() {
        val size = DpSize(150.dp, 150.dp)
        for (kind in WidgetKind.entries) {
            for (preset in kind.presets(WidgetStyle())) {
                val state = preset.options.toPreferences()
                val picture = runBlocking { kind.newWidget().picture(context, state, size) }.show(size)
                val widget = render(kind.newWidget(), preset.options, size)
                lateinit var bitmaps: List<Bitmap>
                onMain { bitmaps = listOf(picture, widget).map { it.drawToBitmap() } }
                assertTrue("$kind ${context.getString(preset.name)}", bitmaps[0].sameAs(bitmaps[1]))
            }
        }
    }

    /** Launchers put an update into the views they already have. Nothing may show twice after that. */
    @Test
    fun drawingAgainChangesNothing() {
        val size = DpSize(300.dp, 250.dp)
        for (kind in WidgetKind.entries) {
            for (preset in kind.presets(WidgetStyle())) {
                val views = runBlocking { kind.newWidget().picture(context, preset.options.toPreferences(), size) }
                val root = views.show(size) as ViewGroup
                lateinit var bitmaps: List<Bitmap>
                onMain {
                    val before = root.drawToBitmap()
                    views.reapply(context.asLauncher(), root.getChildAt(0))
                    root.layoutAt(size)
                    bitmaps = listOf(before, root.drawToBitmap())
                }
                assertTrue("$kind ${context.getString(preset.name)}", bitmaps[0].sameAs(bitmaps[1]))
            }
        }
    }
}
