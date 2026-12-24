package io.github.hussainhacko_svg.tonal.widgets.battery

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class PowerState { OnBattery, PluggedIn, Charging, Full }

data class Battery(val percent: Int, val state: PowerState)

/**
 * The battery as last read. Observable, so that widgets being drawn pick up a change. Android keeps
 * the current state at hand, so reading it is instant.
 */
object BatteryMonitor {
    /** Null when the device does not report a battery. */
    var current: Battery? by mutableStateOf(null)
        internal set

    /** Tests replace this to show other batteries. */
    internal var read: (Context) -> Battery? = ::readBattery

    fun refresh(context: Context) {
        current = read(context)
    }
}

private fun readBattery(context: Context): Battery? {
    val intent = context.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return null
    return batteryFrom(
        level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
        scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1),
        status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1),
        plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0,
        present = intent.getBooleanExtra(BatteryManager.EXTRA_PRESENT, true),
    )
}

internal fun batteryFrom(level: Int, scale: Int, status: Int, plugged: Boolean, present: Boolean): Battery? {
    if (!present || level < 0 || scale <= 0) return null
    val state = when {
        status == BatteryManager.BATTERY_STATUS_FULL -> PowerState.Full
        status == BatteryManager.BATTERY_STATUS_CHARGING -> PowerState.Charging
        plugged -> PowerState.PluggedIn
        else -> PowerState.OnBattery
    }
    return Battery((level * 100 / scale).coerceIn(0, 100), state)
}
