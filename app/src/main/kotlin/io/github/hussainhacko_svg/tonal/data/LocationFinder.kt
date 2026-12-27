package io.github.hussainhacko_svg.tonal.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** Finds the user's approximate location, only while the app is open. Works without Google Play Services. */
object LocationFinder {
    const val PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

    private const val TIMEOUT_MILLIS = 15_000L

    /** Weather hardly changes over the distance covered in this time. */
    private const val RECENT_MINUTES = 15L

    fun isAllowed(context: Context): Boolean = context.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED

    /** Stop a pending fix as soon as the requesting screen is no longer visible. */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun find(context: Context, lifecycle: Lifecycle): Place? =
        lifecycle.currentStateFlow.map { it.isAtLeast(Lifecycle.State.STARTED) }.distinctUntilChanged()
            .mapLatest { visible -> if (visible) find(context) else null }.first()

    /** A permission or location provider can disappear between the checks and the request. */
    private suspend fun find(context: Context): Place? = try {
        readLocation(context)
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    @SuppressLint("MissingPermission") // Checked by isAllowed.
    private suspend fun readLocation(context: Context): Place? {
        if (!isAllowed(context)) return null
        val manager = context.getSystemService(LocationManager::class.java)
        val providers = listOf(LocationManager.FUSED_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .filter { it in manager.allProviders && manager.isProviderEnabled(it) }
        val lastKnown = providers.mapNotNull(manager::getLastKnownLocation).maxByOrNull { it.elapsedRealtimeNanos }
        val location = lastKnown?.takeIf { it.isRecent() } ?: manager.firstOf(context, providers) ?: lastKnown
        return location?.let { Place.at(name = null, it.latitude, it.longitude) }
    }

    private fun Location.isRecent(): Boolean =
        SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos < TimeUnit.MINUTES.toNanos(RECENT_MINUTES)

    /** Asks every provider at once, because some never answer indoors. */
    private suspend fun LocationManager.firstOf(context: Context, providers: List<String>): Location? =
        withTimeoutOrNull(TIMEOUT_MILLIS) {
            channelFlow { providers.forEach { launch { send(current(context, it)) } } }.filterNotNull().firstOrNull()
        }

    @SuppressLint("MissingPermission")
    private suspend fun LocationManager.current(context: Context, provider: String): Location? =
        suspendCancellableCoroutine { continuation ->
            val signal = CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }
            getCurrentLocation(provider, signal, context.mainExecutor) { continuation.resume(it) }
        }
}
