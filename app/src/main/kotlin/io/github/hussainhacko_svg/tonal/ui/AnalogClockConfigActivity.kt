package io.github.hussainhacko_svg.tonal.ui

import androidx.compose.runtime.Composable
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClock
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockFace
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockMarkers

class AnalogClockConfigActivity : WidgetConfigActivity<AnalogClockOptions>(
    widget = AnalogClock(),
    receiver = AnalogClockReceiver::class.java,
    title = R.string.analog_clock_name,
    readOptions = AnalogClockOptions::from,
) {
    @Composable
    override fun OwnOptions(options: AnalogClockOptions, onChange: (AnalogClockOptions) -> Unit) {
        ChoiceOption(R.string.option_face, ClockFace.entries, options.face, { it.label }) {
            onChange(options.copy(face = it))
        }
        ChoiceOption(R.string.option_markers, ClockMarkers.entries, options.markers, { it.label }) {
            onChange(options.copy(markers = it))
        }
        SwitchOption(R.string.option_show_seconds, options.showSeconds) { onChange(options.copy(showSeconds = it)) }
    }
}
