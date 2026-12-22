package io.github.hussainhacko_svg.tonal.widgets

import androidx.datastore.preferences.core.Preferences
import io.github.hussainhacko_svg.tonal.design.WidgetStyle

/** The choices for one placed widget: the shared style, plus any of its own. */
interface WidgetOptions<T : WidgetOptions<T>> {
    val style: WidgetStyle

    fun withStyle(style: WidgetStyle): T

    fun toPreferences(): Preferences
}
