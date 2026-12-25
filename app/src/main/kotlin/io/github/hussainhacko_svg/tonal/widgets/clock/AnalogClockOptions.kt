package io.github.hussainhacko_svg.tonal.widgets.clock

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import io.github.hussainhacko_svg.tonal.design.enum

enum class ClockFace(@param:StringRes val label: Int, @param:DrawableRes val drawing: Int?) {
    Circle(R.string.face_circle, R.drawable.clock_face_circle),
    Square(R.string.face_square, R.drawable.clock_face_square),
    Cookie(R.string.face_cookie, R.drawable.clock_face_cookie),
    Flower(R.string.face_flower, R.drawable.clock_face_flower),
    Clover(R.string.face_clover, R.drawable.clock_face_clover),
    None(R.string.face_none, null),
    Pill(R.string.face_pill, R.drawable.clock_face_pill),
    Sun(R.string.face_sun, R.drawable.clock_face_sun),
}

enum class ClockMarkers(@param:StringRes val label: Int, @param:DrawableRes val dial: Int) {
    Dots(R.string.markers_dots, R.drawable.clock_dial_dots),
    Lines(R.string.markers_lines, R.drawable.clock_dial_lines),
    Numbers(R.string.markers_numbers, R.drawable.clock_dial_empty),
    None(R.string.markers_none, R.drawable.clock_dial_empty),
    Quarters(R.string.markers_quarters, R.drawable.clock_dial_quarters),
    Minutes(R.string.markers_minutes, R.drawable.clock_dial_minutes),
}

enum class ClockHands(@param:StringRes val label: Int, @param:DrawableRes val hour: Int, @param:DrawableRes val minute: Int) {
    Standard(R.string.hands_standard, R.drawable.clock_hand_hour, R.drawable.clock_hand_minute),
    Slim(R.string.hands_slim, R.drawable.clock_hand_hour_slim, R.drawable.clock_hand_minute_slim),
    Bold(R.string.hands_bold, R.drawable.clock_hand_hour_bold, R.drawable.clock_hand_minute_bold),
    Classic(R.string.hands_classic, R.drawable.clock_hand_hour_classic, R.drawable.clock_hand_minute_classic),
}

data class AnalogClockOptions(
    override val style: WidgetStyle = WidgetStyle(),
    val face: ClockFace = ClockFace.Cookie,
    val markers: ClockMarkers = ClockMarkers.Dots,
    val showSeconds: Boolean = false,
    val hands: ClockHands = ClockHands.Standard,
) : WidgetOptions<AnalogClockOptions> {
    override fun withStyle(style: WidgetStyle) = copy(style = style)

    override fun toPreferences(): Preferences = mutablePreferencesOf().also {
        style.writeTo(it)
        it[FACE] = face.name
        it[MARKERS] = markers.name
        it[SHOW_SECONDS] = showSeconds
        it[HANDS] = hands.name
    }

    companion object {
        private val FACE = stringPreferencesKey("face")
        private val MARKERS = stringPreferencesKey("markers")
        private val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        private val HANDS = stringPreferencesKey("hands")

        fun from(preferences: Preferences): AnalogClockOptions {
            val default = AnalogClockOptions()
            return AnalogClockOptions(
                style = WidgetStyle.from(preferences),
                face = preferences.enum(FACE, default.face),
                markers = preferences.enum(MARKERS, default.markers),
                showSeconds = preferences[SHOW_SECONDS] ?: default.showSeconds,
                hands = preferences.enum(HANDS, default.hands),
            )
        }
    }
}
