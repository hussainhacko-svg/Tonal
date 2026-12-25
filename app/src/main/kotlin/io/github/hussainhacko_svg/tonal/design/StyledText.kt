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
    alignment: WidgetAlignment = style.alignment,
) {
    val clock = RemoteViews(context.packageName, style.font.clockLayout).apply {
        setInt(R.id.styled_text, "setMaxLines", lines)
        setInt(R.id.styled_text, "setGravity", alignment.gravity)
        setCharSequence(R.id.styled_text, "setFormat12Hour", format12)
        setCharSequence(R.id.styled_text, "setFormat24Hour", format24)
        color.applyTo(this, R.id.styled_text, "setTextColor", style.swapsInDark)
    }
    removeAllViews(slot)
    addView(slot, clock)
}

/** Puts text in the given slot, using the style's font. The text grows to fill the slot. */
fun RemoteViews.setStyledText(
    context: Context,
    @IdRes slot: Int,
    style: WidgetStyle,
    color: WidgetColor,
    text: CharSequence,
    alignment: WidgetAlignment = style.alignment,
    lines: Int = 1,
) {
    removeAllViews(slot)
    addView(slot, styledText(context, style, color, text, alignment, lines))
}

internal fun styledText(
    context: Context,
    style: WidgetStyle,
    color: WidgetColor,
    text: CharSequence,
    alignment: WidgetAlignment,
    lines: Int,
) = RemoteViews(context.packageName, style.font.textLayout).apply {
    setInt(R.id.styled_text, "setMaxLines", lines)
    setInt(R.id.styled_text, "setGravity", alignment.gravity)
    setTextViewText(R.id.styled_text, text)
    color.applyTo(this, R.id.styled_text, "setTextColor", style.swapsInDark)
}

private val WidgetAlignment.gravity: Int
    get() = Gravity.CENTER_VERTICAL or when (this) {
        WidgetAlignment.Start -> Gravity.START
        WidgetAlignment.Center -> Gravity.CENTER_HORIZONTAL
        WidgetAlignment.End -> Gravity.END
    }
