package io.github.hussainhacko_svg.tonal.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.graphics.createBitmap
import io.github.hussainhacko_svg.tonal.widgets.battery.BatteryLook
import io.github.hussainhacko_svg.tonal.widgets.battery.drawBattery

private const val SIZE = 168
private const val PERCENT = 70
private const val FAINT = 90

/** A small drawing of [look] for choosing it. White, to be tinted. */
internal fun batteryLookPicture(look: BatteryLook, mirrored: Boolean): Bitmap {
    val picture = createBitmap(SIZE, SIZE)
    val canvas = Canvas(picture)
    val size = SIZE.toFloat()
    fun paint(alpha: Int = 255) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        this.alpha = alpha
    }
    when (look) {
        BatteryLook.Ring -> {
            val oval = RectF(16f, 16f, size - 16, size - 16)
            fun line(alpha: Int) = paint(alpha).apply {
                style = Paint.Style.STROKE
                strokeWidth = 18f
            }
            canvas.drawOval(oval, line(FAINT))
            canvas.drawArc(oval, -90f, 360f * PERCENT / 100, false, line(255))
        }
        BatteryLook.Bar -> {
            if (mirrored) canvas.scale(-1f, 1f, size / 2, 0f)
            val top = size / 2 - 14
            canvas.drawRoundRect(0f, top, size, top + 28, 14f, 14f, paint(FAINT))
            canvas.drawRoundRect(0f, top, size * PERCENT / 100, top + 28, 14f, 14f, paint())
        }
        BatteryLook.Number -> canvas.drawText(
            "%",
            size / 2,
            size * 0.78f,
            paint().apply {
                textSize = size * 0.8f
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            },
        )
        else -> {
            val isLow = look == BatteryLook.Segments
            val height = if (isLow) SIZE * 2 / 5 else SIZE
            val drawn = drawBattery(look, PERCENT, SIZE, height, mirrored)
            val top = (SIZE - height) / 2f
            // The filling shape is outlined, so its content is the faint part there.
            val isFill = look == BatteryLook.Fill
            val isCased = isFill || look == BatteryLook.Outline
            canvas.drawBitmap(drawn.rest, 0f, top, paint(if (isCased) 255 else FAINT))
            canvas.drawBitmap(drawn.level, 0f, top, paint(if (isFill) FAINT else 255))
        }
    }
    return picture
}
