package io.github.hussainhacko_svg.tonal.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** Finds the user's approximate location, only while the app is open. Works without Google Play Services. */
object LocationFinder {
    const val PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

    private const val TIMEOUT_MILLIS = 15_000L

    fun isAllowed(context: Context): Boolean = context.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED

    /** Null without permission, when location is turned off, or when no location can be found. */
    @SuppressLint("MissingPermission") // Checked by isAllowed.
    suspend fun find(context: Context): Place? {
        if (!isAllowed(context)) return null
        val manager = context.getSystemService(LocationManager::class.java)
        val providers = listOf(LocationManager.FUSED_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .filter { it in manager.allProviders && manager.isProviderEnabled(it) }
        val location = providers.firstNotNullOfOrNull { provider ->
            withTimeoutOrNull(TIMEOUT_MILLIS) { manager.current(context, provider) }
        } ?: providers.mapNotNull(manager::getLastKnownLocation).maxByOrNull { it.time }
        return location?.let { Place.at(name = null, it.latitude, it.longitude) }
    }

    @SuppressLint("MissingPermission")
    private suspend fun LocationManager.current(context: Context, provider: String): Location? =
        suspendCancellableCoroutine { continuation ->
            val signal = CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }
            getCurrentLocation(provider, signal, context.mainExecutor) { continuation.resume(it) }
        }
}
