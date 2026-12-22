package io.github.hussainhacko_svg.tonal.widgets

import android.content.res.Resources
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * The system language, which the launcher uses to format clocks and dates. It can differ from the
 * app's own language.
 *
 * Observable because Glance skips content whose inputs are unchanged. Without this, a widget
 * updated shortly before a language change would keep the old language. Receivers must call
 * [refresh] on ACTION_LOCALE_CHANGED.
 */
object SystemLocale {
    var current: Locale by mutableStateOf(read())
        private set

    fun refresh() {
        current = read()
    }

    private fun read(): Locale = Resources.getSystem().configuration.locales[0]
}
