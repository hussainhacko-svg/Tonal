package io.github.hussainhacko_svg.tonal

import android.os.Parcelable
import android.util.SparseArray
import android.view.View
import android.widget.ProgressBar
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hussainhacko_svg.tonal.widgets.battery.Battery
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryLook
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryMonitor
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidget
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.PowerState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BatteryWidgetTest {
    private val realRead = BatteryMonitor.read

    @After
    fun readTheRealBatteryAgain() {
        BatteryMonitor.read = realRead
    }

    @Test
    fun ringFitsInEveryStyle() = assertFits(BatteryLook.Ring)

    @Test
    fun barFitsInEveryStyle() = assertFits(BatteryLook.Bar)

    @Test
    fun numberFitsInEveryStyle() = assertFits(BatteryLook.Number)

    @Test
    fun missingBatteryIsExplained() {
        BatteryMonitor.read = { null }
        val problems = problemsInEveryStyle(::BatteryWidget, BatteryWidgetOptions(showStatus = false), SIZES) { root, _ ->
            root.styledTexts().mapNotNull { it.clipping() }
        }
        assertTrue(problems.take(20).joinToString("\n"), problems.isEmpty())
    }

    /** Charging adds an icon, which takes space from the text. The widest percentage and every status, in both languages. */
    private fun assertFits(look: BatteryLook) {
        BatteryMonitor.read = { Battery(100, PowerState.Charging) }
        val texts = TEST_LOCALES.flatMap { locale ->
            val strings = context.withLocale(locale)
            listOf(R.string.battery_name, R.string.battery_plugged_in, R.string.battery_charging, R.string.battery_full).map(strings::getString)
        }
        val problems = problemsInEveryStyle(::BatteryWidget, BatteryWidgetOptions(look = look), SIZES) { root, _ ->
            root.styledTexts().flatMap { text ->
                val samples = if (text.text.any(Char::isDigit)) listOf("100%", "١٠٠٪؜") else texts
                text.clippingOf(samples)
            }
        }
        assertTrue(problems.take(20).joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun showsTheRealLevel() {
        val root = render(BatteryWidget(), BatteryWidgetOptions(), DpSize(150.dp, 170.dp))
        val battery: Battery? = BatteryMonitor.current
        assertNotNull(battery)
        assertEquals(battery!!.percent, root.findViewById<ProgressBar>(R.id.battery_progress).progress)
    }

    /** Launchers save and restore the state of views, which must not bring back another level. */
    @Test
    fun launchersCannotRestoreAnotherLevel() {
        for (look in listOf(BatteryLook.Ring, BatteryLook.Bar)) {
            for (size in listOf(DpSize(160.dp, 70.dp), DpSize(150.dp, 170.dp))) {
                BatteryMonitor.read = { Battery(40, PowerState.OnBattery) }
                val old = render(BatteryWidget(), BatteryWidgetOptions(look = look), size)
                BatteryMonitor.read = { Battery(90, PowerState.OnBattery) }
                val new = render(BatteryWidget(), BatteryWidgetOptions(look = look), size)
                onMain { new.restoreHierarchyState(SparseArray<Parcelable>().also(old::saveHierarchyState)) }
                assertEquals("$look at $size", 90, new.findViewById<ProgressBar>(R.id.battery_progress).progress)
            }
        }
    }

    private companion object {
        val SIZES = listOf(
            DpSize(40.dp, 40.dp),
            DpSize(70.dp, 90.dp),
            DpSize(120.dp, 40.dp),
            DpSize(180.dp, 90.dp),
            DpSize(150.dp, 170.dp),
            DpSize(320.dp, 170.dp),
        )
    }
}
