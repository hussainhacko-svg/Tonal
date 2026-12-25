package io.github.hussainhacko_svg.tonal.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalLook

class DigitalClockConfigActivity : WidgetConfigActivity<DigitalClockOptions>(
    widget = DigitalClock(),
    receiver = DigitalClockReceiver::class.java,
    title = R.string.digital_clock_name,
    readOptions = DigitalClockOptions::from,
) {
    @Composable
    override fun lookPicture(options: DigitalClockOptions) = painterResource(options.look.picture)

    @Composable
    override fun OwnOptions(panel: Panel, options: DigitalClockOptions, onChange: (DigitalClockOptions) -> Unit) {
        LookOption(
            title = null,
            choices = DigitalLook.entries,
            selected = options.look,
            label = { it.label },
            picture = { painterResource(it.picture) },
            style = options.style,
        ) {
            onChange(options.copy(look = it))
        }
        SwitchOption(R.string.option_show_date, options.showDate) { onChange(options.copy(showDate = it)) }
    }
}

private val DigitalLook.picture: Int
    get() = when (this) {
        DigitalLook.Standard -> R.drawable.digital_pick_standard
        DigitalLook.Stacked -> R.drawable.digital_pick_stacked
        DigitalLook.LargeHours -> R.drawable.digital_pick_large_hours
        DigitalLook.Tiles -> R.drawable.digital_pick_tiles
    }
