package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarLook
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarOptions
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarReceiver
import io.github.hussainhacko_svg.tonal.widgets.calendar.CalendarWidget
import io.github.hussainhacko_svg.tonal.widgets.calendar.FirstDay
import io.github.hussainhacko_svg.tonal.widgets.calendar.NewDayAlarm

class CalendarConfigActivity : WidgetConfigActivity<CalendarOptions>(
    widget = CalendarWidget(),
    receiver = CalendarReceiver::class.java,
    title = R.string.calendar_name,
    readOptions = CalendarOptions::from,
) {
    @Composable
    override fun lookPicture(options: CalendarOptions) = painterResource(options.look.picture)

    @Composable
    override fun OwnOptions(panel: Panel, options: CalendarOptions, onChange: (CalendarOptions) -> Unit) {
        LookOption(
            title = null,
            choices = CalendarLook.entries,
            selected = options.look,
            label = { it.label },
            picture = { painterResource(it.picture) },
            style = options.style,
        ) {
            onChange(options.copy(look = it))
        }
        Text(
            text = stringResource(R.string.calendar_looks_note),
            modifier = Modifier.padding(vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ChoiceOption(R.string.option_first_day, FirstDay.entries, options.firstDay, { it.label }) { onChange(options.copy(firstDay = it)) }
    }

    override fun onSaved() = NewDayAlarm.sync(this)
}

@get:DrawableRes
private val CalendarLook.picture: Int
    get() = when (this) {
        CalendarLook.Month -> R.drawable.calendar_pick_month
        CalendarLook.Split -> R.drawable.calendar_pick_split
        CalendarLook.Tiles -> R.drawable.calendar_pick_tiles
        CalendarLook.Week -> R.drawable.calendar_pick_week
        CalendarLook.Dots -> R.drawable.calendar_pick_dots
    }
