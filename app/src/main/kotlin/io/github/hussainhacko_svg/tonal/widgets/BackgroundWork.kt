package io.github.hussainhacko_svg.tonal.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Work that repeats while at least one widget of the given [receivers] is on a home screen. */
class PeriodicWidgetWork(
    private val name: String,
    private val worker: Class<out CoroutineWorker>,
    private val minutes: Long,
    private val receivers: List<Class<out AppWidgetProvider>>,
    private val constraints: Constraints = Constraints.NONE,
) {
    /** Whether a widget that needs this work is on a home screen. */
    fun isNeeded(context: Context): Boolean {
        val widgets = AppWidgetManager.getInstance(context)
        return receivers.any { widgets.getAppWidgetIds(ComponentName(context, it)).isNotEmpty() }
    }

    /** Starts or stops the work, whichever the placed widgets need. Work that already runs is left alone. */
    fun sync(context: Context) {
        val workManager = WorkManager.getInstance(context)
        if (isNeeded(context)) {
            val request = PeriodicWorkRequest.Builder(worker, minutes, TimeUnit.MINUTES).setConstraints(constraints).build()
            workManager.enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.KEEP, request)
        } else {
            workManager.cancelUniqueWork(name)
        }
    }
}
