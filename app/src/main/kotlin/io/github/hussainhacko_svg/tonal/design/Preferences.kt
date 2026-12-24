package io.github.hussainhacko_svg.tonal.design

import androidx.datastore.preferences.core.Preferences

/** The stored choice, or [default] if there is none or this version does not know it. */
inline fun <reified T : Enum<T>> Preferences.enum(key: Preferences.Key<String>, default: T): T =
    enumValues<T>().find { it.name == this[key] } ?: default
