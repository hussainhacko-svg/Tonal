package io.github.hussainhacko_svg.tonal.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClock
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockOptions
import io.github.hussainhacko_svg.tonal.widgets.clock.AnalogClockReceiver
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockFace
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockHands
import io.github.hussainhacko_svg.tonal.widgets.clock.ClockMarkers

class AnalogClockConfigActivity : WidgetConfigActivity<AnalogClockOptions>(
    widget = AnalogClock(),
    receiver = AnalogClockReceiver::class.java,
    title = R.string.analog_clock_name,
    readOptions = AnalogClockOptions::from,
) {
    @Composable
    override fun lookPicture(options: AnalogClockOptions) = painterResource(options.face.drawing ?: options.hands.picture)

    @Composable
    override fun OwnOptions(panel: Panel, options: AnalogClockOptions, onChange: (AnalogClockOptions) -> Unit) {
        LookOption(
            title = R.string.option_face,
            choices = ClockFace.entries,
            selected = options.face,
            label = { it.label },
            picture = { painterResource(it.drawing ?: R.drawable.clock_pick_hands_standard) },
            style = options.style,
        ) {
            onChange(options.copy(face = it))
        }
        LookOption(
            title = R.string.option_hands,
            choices = ClockHands.entries,
            selected = options.hands,
            label = { it.label },
            picture = { painterResource(it.picture) },
            style = options.style,
        ) {
            onChange(options.copy(hands = it))
        }
        LookOption(
            title = R.string.option_markers,
            choices = ClockMarkers.entries,
            selected = options.markers,
            label = { it.label },
            picture = { painterResource(if (it == ClockMarkers.Numbers) R.drawable.clock_pick_numbers else it.dial) },
            style = options.style,
        ) {
            onChange(options.copy(markers = it))
        }
        SwitchOption(R.string.option_show_seconds, options.showSeconds) { onChange(options.copy(showSeconds = it)) }
    }
}

private val ClockHands.picture: Int
    get() = when (this) {
        ClockHands.Standard -> R.drawable.clock_pick_hands_standard
        ClockHands.Slim -> R.drawable.clock_pick_hands_slim
        ClockHands.Bold -> R.drawable.clock_pick_hands_bold
        ClockHands.Classic -> R.drawable.clock_pick_hands_classic
    }
