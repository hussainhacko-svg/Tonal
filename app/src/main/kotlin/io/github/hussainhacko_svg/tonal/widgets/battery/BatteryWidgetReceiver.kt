package io.github.hussainhacko_svg.tonal.widgets.battery

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.github.hussainhacko_svg.tonal.widgets.LocalizedWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.PeriodicWidgetWork
import io.github.hussainhacko_svg.tonal.widgets.launchAsync

/** Android tells apps about chargers right away, but not about the level, so that is read regularly. */
class BatteryWidgetReceiver : LocalizedWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatteryWidget()

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED, Intent.ACTION_POWER_DISCONNECTED -> launchAsync { refreshBatteryWidgets(context) }
            else -> super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        BatteryWork.sync(context)
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        BatteryWork.sync(context)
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
}
