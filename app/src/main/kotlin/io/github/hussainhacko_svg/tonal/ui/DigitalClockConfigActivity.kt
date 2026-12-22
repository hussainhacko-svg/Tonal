package io.github.hussainhacko_svg.tonal.ui

import androidx.compose.runtime.Composable
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockReceiver

class DigitalClockConfigActivity : WidgetConfigActivity<DigitalClockOptions>(
    widget = DigitalClock(),
    receiver = DigitalClockReceiver::class.java,
    title = R.string.digital_clock_name,
    readOptions = DigitalClockOptions::from,
) {
    @Composable
    override fun OwnOptions(options: DigitalClockOptions, onChange: (DigitalClockOptions) -> Unit) {
        SwitchOption(R.string.option_show_date, options.showDate) { onChange(options.copy(showDate = it)) }
    }
}
