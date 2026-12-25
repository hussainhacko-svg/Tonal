package io.github.hussainhacko_svg.tonal.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryLook
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidget
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryWork

class BatteryWidgetConfigActivity : WidgetConfigActivity<BatteryWidgetOptions>(
    widget = BatteryWidget(),
    receiver = BatteryWidgetReceiver::class.java,
    title = R.string.battery_name,
    readOptions = BatteryWidgetOptions::from,
) {
    @Composable
    override fun OwnOptions(options: BatteryWidgetOptions, onChange: (BatteryWidgetOptions) -> Unit) {
        val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
        LookOption(
            title = R.string.option_battery_look,
            choices = BatteryLook.entries,
            selected = options.look,
            label = { it.label },
            picture = { look -> remember(look, mirrored) { BitmapPainter(batteryLookPicture(look, mirrored).asImageBitmap()) } },
        ) {
            onChange(options.copy(look = it))
        }
        SwitchOption(R.string.option_show_status, options.showStatus) { onChange(options.copy(showStatus = it)) }
        Text(
            text = stringResource(R.string.battery_delay_note),
            modifier = Modifier.padding(bottom = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    override fun onSaved() = BatteryWork.sync(this)
}
