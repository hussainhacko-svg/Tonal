package io.github.hussainhacko_svg.tonal.widgets.weather

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import androidx.datastore.preferences.core.Preferences
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.lifecycle.Lifecycle
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.github.hussainhacko_svg.tonal.data.LocationFinder
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.WeatherRepository
import io.github.hussainhacko_svg.tonal.data.WeatherStore
import io.github.hussainhacko_svg.tonal.widgets.LocalizedWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.PeriodicWidgetWork
import kotlinx.coroutines.flow.first

private const val MANUAL = "manual"
private const val REFRESH_NOW = "weather-now"
private const val WHEN_ONLINE = "weather-online"

abstract class WeatherWidgetReceiver : LocalizedWidgetReceiver() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WeatherWork.sync(context)
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WeatherWork.sync(context)
        if (!WeatherWork.isNeeded(context)) {
            val manager = WorkManager.getInstance(context)
            manager.cancelUniqueWork(WHEN_ONLINE)
            manager.cancelUniqueWork(REFRESH_NOW)
        }
    }
}

class CurrentWeatherReceiver : WeatherWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CurrentWeatherWidget()
}

class ForecastReceiver : WeatherWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ForecastWidget()
}

/**
 * Hourly, because forecasts come in hours. It needs no network: without one, widgets still move on
 * to the present hour of the forecast they have.
 */
internal val WeatherWork = PeriodicWidgetWork(
    name = "weather",
    worker = WeatherWorker::class.java,
    minutes = 60,
    receivers = listOf(CurrentWeatherReceiver::class.java, ForecastReceiver::class.java),
)

class WeatherWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val context = applicationContext
        val places = placesInUse(context).distinctBy { it.key }
        val store = WeatherStore(context)
        val repository = WeatherRepository(context)
        val isManual = inputData.getBoolean(MANUAL, false)
        store.keepOnly(places)
        if (isManual || isOnline(context)) {
            // Widgets drawn now can show that the weather is being updated.
            if (isManual) updateWeatherWidgets(context)
            places.forEach { repository.refresh(it, isManual) }
        } else {
            // Being offline is no reason to wait longer before the next attempt, so only widgets
            // with nothing to show count it as an error, which they then explain.
            places.filter { store.record(it).first()?.weather?.now(System.currentTimeMillis()) == null }
                .forEach { repository.refresh(it) }
            if (places.isNotEmpty() && WeatherWork.isNeeded(context)) refreshWhenOnline(context)
        }
        updateWeatherWidgets(context)
        return Result.success()
    }
}

private fun isOnline(context: Context) = context.getSystemService(ConnectivityManager::class.java).activeNetwork != null

private fun refreshWhenOnline(context: Context) {
    val request = OneTimeWorkRequest.Builder(WeatherWorker::class.java)
        .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
        .setInputData(workDataOf(MANUAL to true))
        .build()
    WorkManager.getInstance(context).enqueueUniqueWork(WHEN_ONLINE, ExistingWorkPolicy.KEEP, request)
}

/** Fetches weather because the user asked for it, even shortly after an error. */
internal fun refreshWeatherNow(context: Context) {
    val request = OneTimeWorkRequest.Builder(WeatherWorker::class.java)
        .setInputData(workDataOf(MANUAL to true))
        .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
        .build()
    WorkManager.getInstance(context).enqueueUniqueWork(REFRESH_NOW, ExistingWorkPolicy.KEEP, request)
}

/** Receives taps on weather widgets. */
class WeatherRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = refreshWeatherNow(context)
}

internal fun refreshIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
    context,
    0,
    Intent(context, WeatherRefreshReceiver::class.java),
    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
)

suspend fun updateWeatherWidgets(context: Context) {
    WeatherClock.refresh()
    CurrentWeatherWidget().updateAll(context)
    ForecastWidget().updateAll(context)
}

private suspend fun placesInUse(context: Context): List<Place> = weatherWidgetIds(context)
    .mapNotNull { readPlace(getAppWidgetState(context, PreferencesGlanceStateDefinition, it)) }

private suspend fun weatherWidgetIds(context: Context) = GlanceAppWidgetManager(context).run {
    getGlanceIds(CurrentWeatherWidget::class.java) + getGlanceIds(ForecastWidget::class.java)
}

/**
 * Moves widgets that show the user's own location to where the user is now. Called when the app is
 * opened, because it never uses the location in the background.
 */
suspend fun followLocation(context: Context, lifecycle: Lifecycle) {
    if (!LocationFinder.isAllowed(context) || !isOnline(context)) return
    val ids = weatherWidgetIds(context).filter { id ->
        readPlace(getAppWidgetState(context, PreferencesGlanceStateDefinition, id))?.let { it.name == null } ?: false
    }
    if (ids.isEmpty()) return
    val place = LocationFinder.find(context, lifecycle) ?: return
    // Until there is weather for the new location, the weather of the last one is more useful than none.
    WeatherRepository(context).refresh(place)
    if (WeatherStore(context).record(place).first()?.weather == null) return
    ids.forEach { id ->
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, id) { it.followIfAutomatic(place) }
    }
    updateWeatherWidgets(context)
}

/** A user may have saved a city or removed this widget while the location or forecast was pending. */
internal fun Preferences.followIfAutomatic(place: Place): Preferences {
    val current = readPlace(this) ?: return this
    if (current.name != null || current == place) return this
    return toMutablePreferences().also(place::writeTo)
}
