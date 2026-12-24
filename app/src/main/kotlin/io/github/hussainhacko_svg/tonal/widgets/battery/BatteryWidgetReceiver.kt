package io.github.hussainhacko_svg.tonal.widgets.battery

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.github.hussainhacko_svg.tonal.widgets.LocalizedWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.PeriodicWidgetWork

class BatteryWidgetReceiver : LocalizedWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatteryWidget()

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        BatteryWork.sync(context)
        BatteryMonitor.refresh(context)
        awaitCharger(context)
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        BatteryWork.sync(context)
        awaitCharger(context)
    }
}

/** 15 minutes is the shortest interval Android allows. */
internal val BatteryWork = PeriodicWidgetWork(
    name = "battery",
    worker = BatteryWorker::class.java,
    minutes = 15,
    receivers = listOf(BatteryWidgetReceiver::class.java),
)

class BatteryWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        refreshBatteryWidgets(applicationContext)
        return Result.success()
    }
}

internal suspend fun refreshBatteryWidgets(context: Context) {
    BatteryMonitor.refresh(context)
    BatteryWidget().updateAll(context)
    awaitCharger(context)
}

/**
 * Updates the widgets once charging starts. Android no longer tells sleeping apps about chargers,
 * but it does start work that waits for one. Nothing similar exists for unplugging, which shows at
 * the next regular update.
 */
private fun awaitCharger(context: Context) {
    val workManager = WorkManager.getInstance(context)
    if (!BatteryWork.isNeeded(context)) {
        workManager.cancelUniqueWork(CHARGER_WORK)
    } else if (BatteryMonitor.current?.state == PowerState.OnBattery) {
        // Only while on battery, or the work would run again at once.
        val whenCharging = Constraints.Builder().setRequiresCharging(true).build()
        val request = OneTimeWorkRequest.Builder(BatteryWorker::class.java).setConstraints(whenCharging).build()
        workManager.enqueueUniqueWork(CHARGER_WORK, ExistingWorkPolicy.KEEP, request)
    }
}

private const val CHARGER_WORK = "battery charger"
