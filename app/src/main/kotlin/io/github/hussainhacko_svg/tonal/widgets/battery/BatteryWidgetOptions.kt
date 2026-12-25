package io.github.hussainhacko_svg.tonal.widgets.battery

import androidx.annotation.StringRes
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.enum
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions

enum class BatteryLook(@param:StringRes val label: Int) {
    Ring(R.string.battery_look_ring),
    Bar(R.string.battery_look_bar),
    Number(R.string.battery_look_number),
    Fill(R.string.battery_look_fill),
    Segments(R.string.battery_look_segments),
    Outline(R.string.battery_look_outline),
    Wave(R.string.battery_look_wave),
    ;

    /** Whether [drawBattery] draws it, instead of a ProgressBar. */
    val isPicture: Boolean get() = this in listOf(Fill, Segments, Outline, Wave)
}

data class BatteryWidgetOptions(
    override val style: WidgetStyle = WidgetStyle(),
    val look: BatteryLook = BatteryLook.Ring,
    val showStatus: Boolean = true,
) : WidgetOptions<BatteryWidgetOptions> {
    override fun withStyle(style: WidgetStyle) = copy(style = style)

    override fun toPreferences(): Preferences = mutablePreferencesOf().also {
        style.writeTo(it)
        it[LOOK] = look.name
        it[SHOW_STATUS] = showStatus
    }

    companion object {
        private val LOOK = stringPreferencesKey("battery_look")
        private val SHOW_STATUS = booleanPreferencesKey("show_status")

        fun from(preferences: Preferences) = BatteryWidgetOptions(
            style = WidgetStyle.from(preferences),
            look = preferences.enum(LOOK, BatteryLook.Ring),
            showStatus = preferences[SHOW_STATUS] ?: true,
        )
    }
}
