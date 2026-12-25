package io.github.hussainhacko_svg.tonal.widgets.calendar

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.glance.appwidget.updateAll
import java.time.LocalDate
import java.time.ZoneId

/** The current date. Observable, because Glance skips content whose inputs have not changed. */
object Today {
    /** Tests replace this. */
    internal var read: () -> LocalDate = LocalDate::now

    var current: LocalDate by mutableStateOf(read())
        private set

    fun refresh() {
        current = read()
    }
}

/**
 * Redraws calendars after midnight. The alarm is inexact and does not wake the phone: if it is
 * asleep, the new day shows shortly after it wakes up.
 */
internal object NewDayAlarm {
    const val ACTION = "io.github.hussainhacko_svg.tonal.NEW_DAY"
    private const val WINDOW = 10 * 60 * 1000L

    fun sync(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val intent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, CalendarReceiver::class.java).setAction(ACTION),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        if (AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, CalendarReceiver::class.java)).isEmpty()) {
            alarms.cancel(intent)
            return
        }
        val midnight = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarms.setWindow(AlarmManager.RTC, midnight, WINDOW, intent)
    }
}

internal suspend fun refreshCalendars(context: Context) {
    Today.refresh()
    NewDayAlarm.sync(context)
    CalendarWidget().updateAll(context)
}
