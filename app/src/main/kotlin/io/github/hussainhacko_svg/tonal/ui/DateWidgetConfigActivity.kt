package io.github.hussainhacko_svg.tonal.ui

import androidx.compose.runtime.Composable
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidget
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetOptions
import io.github.hussainhacko_svg.tonal.widgets.date.DateWidgetReceiver

class DateWidgetConfigActivity : WidgetConfigActivity<DateWidgetOptions>(
    widget = DateWidget(),
    receiver = DateWidgetReceiver::class.java,
    title = R.string.date_name,
    readOptions = DateWidgetOptions::from,
) {
    override val ownTab = R.string.tab_content

    @Composable
    override fun OwnOptions(options: DateWidgetOptions, onChange: (DateWidgetOptions) -> Unit) {
        SwitchOption(R.string.option_show_weekday, options.showWeekday) { onChange(options.copy(showWeekday = it)) }
    }
}
