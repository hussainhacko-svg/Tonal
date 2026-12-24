package io.github.hussainhacko_svg.tonal.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Fetches weather into the [WeatherStore], from where widgets read it. */
class WeatherRepository(
    context: Context,
    private val provider: WeatherProvider = OpenMeteo,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val store = WeatherStore(context.applicationContext)

    /** Fetches the weather unless that happened recently. After an error the last weather stays. */
    suspend fun refresh(place: Place, manual: Boolean = false) = lock.withLock {
        val record = store.record(place).first() ?: WeatherRecord()
        val now = clock()
        if (!record.isDue(now, manual)) return@withLock
        updating = true
        try {
            val result = try {
                WeatherRecord(provider.forecast(place, now))
            } catch (_: IOException) {
                record.copy(failures = record.failures + 1, failedAt = now)
            }
            store.save(place, result)
        } finally {
            updating = false
        }
    }

    companion object {
        /** One request at a time, so that widgets for the same place do not both fetch it. */
        private val lock = Mutex()

        /** Whether weather is being fetched right now. Observable by widgets. */
        var updating: Boolean by mutableStateOf(false)
            internal set
    }
}
