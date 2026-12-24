package io.github.hussainhacko_svg.tonal

import android.os.BatteryManager
import androidx.datastore.preferences.core.emptyPreferences
import io.github.hussainhacko_svg.tonal.widgets.battery.Battery
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryLook
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.PowerState
import io.github.hussainhacko_svg.tonal.widgets.battery.batteryFrom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryTest {
    private fun read(
        level: Int = 50,
        scale: Int = 100,
        status: Int = BatteryManager.BATTERY_STATUS_DISCHARGING,
        plugged: Boolean = false,
        present: Boolean = true,
    ) = batteryFrom(level, scale, status, plugged, present)

    @Test
    fun scalesTheLevel() {
        assertEquals(Battery(25, PowerState.OnBattery), read(level = 50, scale = 200))
    }

    @Test
    fun tellsPowerStatesApart() {
        assertEquals(PowerState.Charging, read(status = BatteryManager.BATTERY_STATUS_CHARGING, plugged = true)?.state)
        assertEquals(PowerState.Full, read(status = BatteryManager.BATTERY_STATUS_FULL, plugged = true)?.state)
        assertEquals(PowerState.PluggedIn, read(status = BatteryManager.BATTERY_STATUS_NOT_CHARGING, plugged = true)?.state)
        assertEquals(PowerState.OnBattery, read()?.state)
    }

    @Test
    fun missingDataIsUnknown() {
        assertNull(read(level = -1))
        assertNull(read(scale = 0))
        assertNull(read(present = false))
    }

    @Test
    fun optionsSurviveStorage() {
        val options = BatteryWidgetOptions(look = BatteryLook.Bar, showStatus = false)
        assertEquals(options, BatteryWidgetOptions.from(options.toPreferences()))
        assertEquals(BatteryWidgetOptions(), BatteryWidgetOptions.from(emptyPreferences()))
    }
}
