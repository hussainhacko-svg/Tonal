package io.github.hussainhacko_svg.tonal.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Work that repeats while at least one widget of the given [receivers] is on a home screen. */
class PeriodicWidgetWork(
    private val name: String,
    private val worker: Class<out CoroutineWorker>,
    private val minutes: Long,
    private val receivers: List<Class<out AppWidgetProvider>>,
    private val constraints: Constraints = Constraints.NONE,
) {
    /** Starts or stops the work, whichever the placed widgets need. Work that already runs is left alone. */
    fun sync(context: Context) {
        val widgets = AppWidgetManager.getInstance(context)
        val workManager = WorkManager.getInstance(context)
        if (receivers.any { widgets.getAppWidgetIds(ComponentName(context, it)).isNotEmpty() }) {
            val request = PeriodicWorkRequest.Builder(worker, minutes, TimeUnit.MINUTES).setConstraints(constraints).build()
            workManager.enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.KEEP, request)
        } else {
            workManager.cancelUniqueWork(name)
        }
    }
}

/** Lets a receiver finish a short task after onReceive returns. */
fun BroadcastReceiver.launchAsync(block: suspend () -> Unit) {
    val result = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
        try {
            block()
        } finally {
            result.finish()
        }
    }
}
