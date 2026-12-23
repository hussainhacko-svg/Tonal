package io.github.hussainhacko_svg.tonal.design

import android.content.Context
import android.view.Gravity
import android.widget.RemoteViews
import androidx.annotation.IdRes
import io.github.hussainhacko_svg.tonal.R

/**
 * Puts a clock or date in the given slot, using the style's font and position. The text grows to
 * fill the slot, and the launcher keeps it up to date.
 */
fun RemoteViews.setStyledClock(
    context: Context,
    @IdRes slot: Int,
    style: WidgetStyle,
    color: WidgetColor,
    format12: CharSequence,
    format24: CharSequence,
    lines: Int = 1,
) {
    val clock = RemoteViews(context.packageName, style.font.clockLayout).apply {
        setInt(R.id.styled_text, "setMaxLines", lines)
        setInt(R.id.styled_text, "setGravity", style.gravity)
        setCharSequence(R.id.styled_text, "setFormat12Hour", format12)
        setCharSequence(R.id.styled_text, "setFormat24Hour", format24)
        color.applyTo(this, R.id.styled_text, "setTextColor", style.swapsInDark)
    }
    removeAllViews(slot)
    addView(slot, clock)
}

/**
 * Sets what TalkBack reads for the whole widget. Needs a spoken_text layout in the widget, with the
 * visible text hidden from accessibility.
 */
fun RemoteViews.setSpokenClock(format12: String, format24: String) {
    setCharSequence(R.id.spoken_text, "setFormat12Hour", format12)
    setCharSequence(R.id.spoken_text, "setFormat24Hour", format24)
}

private val WidgetStyle.gravity: Int
    get() = Gravity.CENTER_VERTICAL or when (alignment) {
        WidgetAlignment.Start -> Gravity.START
        WidgetAlignment.Center -> Gravity.CENTER_HORIZONTAL
        WidgetAlignment.End -> Gravity.END
    }
