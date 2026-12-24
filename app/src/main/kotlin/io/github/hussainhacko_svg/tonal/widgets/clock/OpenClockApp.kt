package io.github.hussainhacko_svg.tonal.widgets.clock

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock

/** Not a Glance action: Glance adds a data URI, and then no clock app matches the intent. */
internal fun openClockApp(context: Context): PendingIntent = PendingIntent.getActivity(
    context,
    0,
    Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
)
