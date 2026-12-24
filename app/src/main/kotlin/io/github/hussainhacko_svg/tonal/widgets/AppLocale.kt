package io.github.hussainhacko_svg.tonal.widgets

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * The language of the app's own words, for widgets that mix them with dates and numbers. Someone
 * can choose another one than the system's. Observable for the same reason as [SystemLocale].
 * Widgets call [refresh] before they draw.
 */
object AppLocale {
    var current: Locale by mutableStateOf(Locale.ROOT)
        private set

    fun refresh(context: Context) {
        current = context.resources.configuration.locales[0]
    }
}
