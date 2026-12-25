package io.github.hussainhacko_svg.tonal.widgets.battery

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withSave
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Two white drawings of the same size, to be tinted and put on top of each other. */
internal class BatteryPicture(
    /** Shows how full the battery is. */
    val level: Bitmap,
    /** What does not change with the level, such as a casing, or the part that is still empty. */
    val rest: Bitmap,
)

/** Larger pictures would look no better, and every update sends them to the launcher. */
private const val MAX_PIXELS = 480

private const val WAVES = 12
private const val COOKIE_WAVES = 9

/**
 * Draws a look that Android has no view for. Pictures instead of a ProgressBar also mean that a
 * launcher cannot restore an old level. [mirrored] fills sideways levels from the right.
 */
internal fun drawBattery(
    look: BatteryLook,
    percent: Int,
    width: Int,
    height: Int,
    mirrored: Boolean = false,
    charging: Boolean = false,
): BatteryPicture {
    val scale = min(1f, MAX_PIXELS / max(width, height).toFloat())
    val w = (width * scale).roundToInt().coerceAtLeast(1)
    val h = (height * scale).roundToInt().coerceAtLeast(1)
    val picture = BatteryPicture(createBitmap(w, h), createBitmap(w, h))
    val level = Canvas(picture.level)
    val rest = Canvas(picture.rest)
    if (mirrored) listOf(level, rest).forEach { it.scale(-1f, 1f, w / 2f, 0f) }
    val share = percent.coerceIn(0, 100) / 100f
    when (look) {
        BatteryLook.Fill -> drawFill(level, rest, share, w.toFloat(), h.toFloat())
        BatteryLook.Segments -> drawSegments(level, rest, share, w.toFloat(), h.toFloat())
        BatteryLook.Outline -> drawOutline(level, rest, share, w.toFloat(), h.toFloat(), charging, mirrored)
        BatteryLook.Wave -> drawWave(level, rest, share, w.toFloat(), h.toFloat())
        BatteryLook.Ring, BatteryLook.Bar, BatteryLook.Number -> error("$look is drawn by views")
    }
    return picture
}

private fun paint(stroke: Float? = null) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.WHITE
    if (stroke != null) {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
}

/** Whether [BatteryLook.Fill] is a round shape that fills upwards, or a box that fills sideways. */
internal fun fillsUpwards(width: Float, height: Float) = width < height * 1.5f

private fun drawFill(level: Canvas, rest: Canvas, share: Float, w: Float, h: Float) {
    val line = (min(w, h) * 0.03f).coerceAtLeast(2f)
    val isSquare = max(w, h) < min(w, h) * 1.15f
    val shape = if (isSquare) {
        circlePath(w / 2, h / 2, min(w, h) / 2 - line, COOKIE_WAVES, 0.035f, 0f, 360f).apply { close() }
    } else {
        val corner = min(w, h) * 0.3f
        Path().apply { addRoundRect(RectF(line / 2, line / 2, w - line / 2, h - line / 2), corner, corner, Path.Direction.CW) }
    }
    rest.drawPath(shape, paint(line))
    if (share == 0f) return
    // Measured from the shape's own edges. An almost empty battery still shows a little.
    val shown = share.coerceAtLeast(0.04f)
    val edges = RectF().also { shape.computeBounds(it, true) }
    level.withClip(shape) {
        if (fillsUpwards(w, h)) {
            drawRect(0f, edges.bottom - edges.height() * shown, w, h, paint())
        } else {
            drawRect(0f, 0f, edges.left + edges.width() * shown, h, paint())
        }
    }
}

private fun drawSegments(level: Canvas, rest: Canvas, share: Float, w: Float, h: Float) {
    val count = (w / (h * 0.55f)).toInt().coerceIn(5, 10)
    // Never looks empty or full before it is.
    val filled = when (share) {
        0f -> 0
        1f -> count
        else -> (share * count).roundToInt().coerceIn(1, count - 1)
    }
    val gap = w / count * 0.18f
    val segment = (w - gap * (count - 1)) / count
    val corner = min(segment, h) * 0.35f
    repeat(count) {
        val left = it * (segment + gap)
        (if (it < filled) level else rest).drawRoundRect(left, 0f, left + segment, h, corner, corner, paint())
    }
}

/** A battery on its side, as large as fits, with the usual proportions. */
private fun drawOutline(level: Canvas, rest: Canvas, share: Float, w: Float, h: Float, charging: Boolean, mirrored: Boolean) {
    val bodyHeight = min(h, w / 2f)
    val line = (bodyHeight * 0.09f).coerceAtLeast(2f)
    val total = bodyHeight * 2f
    val left = (w - total) / 2
    val top = (h - bodyHeight) / 2
    val knob = total * 0.06f
    val body = RectF(left + line / 2, top + line / 2, left + total - knob - line, top + bodyHeight - line / 2)
    val corner = bodyHeight * 0.28f
    rest.drawRoundRect(body, corner, corner, paint(line))
    rest.drawRoundRect(
        RectF(left + total - knob, top + bodyHeight * 0.32f, left + total, top + bodyHeight * 0.68f),
        knob / 2, knob / 2, paint(),
    )
    val inside = RectF(body).apply { inset(line * 1.3f, line * 1.3f) }
    val innerCorner = (corner - line * 1.3f).coerceAtLeast(1f)
    if (share > 0f) {
        val shape = Path().apply { addRoundRect(inside, innerCorner, innerCorner, Path.Direction.CW) }
        level.withClip(shape) {
            drawRect(inside.left, inside.top, inside.left + inside.width() * share, inside.bottom, paint())
        }
    }
    if (charging) {
        // Cut out of the full part and drawn on the empty part, so it shows at any level.
        val cut = paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.XOR) }
        level.withSave {
            if (mirrored) scale(-1f, 1f, inside.centerX(), 0f)
            translate(inside.centerX(), inside.centerY())
            drawPath(bolt(inside.height() * 0.8f), cut)
        }
    }
}

private fun bolt(size: Float) = Path().apply {
    val points = listOf(0.12f to -0.5f, -0.3f to 0.08f, -0.03f to 0.08f, -0.12f to 0.5f, 0.3f to -0.08f, 0.03f to -0.08f)
    points.forEachIndexed { index, (x, y) -> if (index == 0) moveTo(x * size, y * size) else lineTo(x * size, y * size) }
    close()
}

private fun drawWave(level: Canvas, rest: Canvas, share: Float, w: Float, h: Float) {
    val size = min(w, h)
    val line = size * 0.075f
    val amplitude = 0.05f
    val radius = (size - line) / 2
    val middle = radius * (1 - amplitude)
    // The round ends reach past the line, so the gap has to be wider than they are.
    val gap = Math.toDegrees((line * 1.7f / middle).toDouble()).toFloat()
    val sweep = 360f * share
    if (share > 0f) {
        val end = if (share == 1f) 360f else sweep.coerceAtMost(360f - gap)
        val path = circlePath(w / 2, h / 2, radius, WAVES, amplitude, 0f, end)
        if (share == 1f) path.close()
        level.drawPath(path, paint(line))
    }
    val from = if (share == 0f) 0f else sweep + gap
    val to = if (share == 0f) 360f else 360f - gap
    if (from < to) rest.drawPath(circlePath(w / 2, h / 2, middle, 0, 0f, from, to), paint(line))
}

/** Part of a circle, clockwise from the top in degrees. [waves] bumps reach out to [radius]. */
private fun circlePath(x: Float, y: Float, radius: Float, waves: Int, amplitude: Float, from: Float, to: Float) = Path().apply {
    val steps = max(1, (to - from).roundToInt())
    for (step in 0..steps) {
        val angle = (from + (to - from) * step / steps) * PI.toFloat() / 180
        val r = radius * (1 - amplitude + amplitude * cos(angle * waves))
        val px = x + r * sin(angle)
        val py = y - r * cos(angle)
        if (step == 0) moveTo(px, py) else lineTo(px, py)
    }
}
