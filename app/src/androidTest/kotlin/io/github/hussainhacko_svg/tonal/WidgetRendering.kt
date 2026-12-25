package io.github.hussainhacko_svg.tonal

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.text.format.DateFormat
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextClock
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.compose
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import io.github.hussainhacko_svg.tonal.design.GradientDirection
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetBorder
import io.github.hussainhacko_svg.tonal.design.WidgetCorners
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.ui.asLauncher
import io.github.hussainhacko_svg.tonal.widgets.WidgetOptions
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Every font, corner, position and the smallest text. */
val TEST_STYLES = WidgetFont.entries.map { WidgetStyle(font = it) } +
    WidgetFont.entries.map { WidgetStyle(font = it, textSize = WidgetStyle.MIN_TEXT_SIZE) } +
    WidgetCorners.entries.map { WidgetStyle(corners = it, border = WidgetBorder.Thick) } +
    WidgetAlignment.entries.map { WidgetStyle(alignment = it, gradient = GradientDirection.Diagonal, opacity = 0) }

/** For looks other than the default: whatever makes text largest, smallest or most confined. */
val EXTREME_STYLES = WidgetFont.entries.map { WidgetStyle(font = it) } +
    WidgetStyle(textSize = WidgetStyle.MIN_TEXT_SIZE) +
    WidgetStyle(corners = WidgetCorners.Full) +
    WidgetStyle(alignment = WidgetAlignment.Start) +
    WidgetStyle(alignment = WidgetAlignment.End)

/** The least a widget can get, then 1x1 and 2x2 on a usual phone, upright and on its side. */
val SMALL_SIZES = listOf(DpSize(40.dp, 40.dp), DpSize(57.dp, 102.dp), DpSize(127.dp, 51.dp), DpSize(130.dp, 220.dp), DpSize(269.dp, 117.dp))

val TEST_LOCALES = listOf(Locale.ENGLISH, Locale.forLanguageTag("ar"))

/** Two-digit days that between them have every weekday and every month. */
private val DATES = (0..11).map { GregorianCalendar(2026, it, 28).time } +
    (20..26).map { GregorianCalendar(2026, Calendar.SEPTEMBER, it).time }

/** The options that differ from the default, to keep messages short. */
private fun WidgetStyle.short(): String =
    (toString().split(", ").toSet() - WidgetStyle().toString().split(", ").toSet()).joinToString()

fun onMain(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync(block)

internal val context = ApplicationProvider.getApplicationContext<Context>()

suspend fun compose(
    widget: GlanceAppWidget,
    options: WidgetOptions<*>,
    size: DpSize,
    context: Context = io.github.hussainhacko_svg.tonal.context,
): RemoteViews =
    // Composing many widgets at once very rarely leaves one waiting forever, inside Glance.
    generateSequence { }.take(3).firstNotNullOf {
        withTimeoutOrNull(10_000) {
            // Glance expects one thread per drawing, and draws placed widgets on the main thread.
            withContext(Dispatchers.Default.limitedParallelism(1)) { widget.compose(context, size = size, state = options.toPreferences()) }
        }
    }

/** Draws a widget the way a launcher does. */
fun render(widget: GlanceAppWidget, options: WidgetOptions<*>, size: DpSize): View =
    runBlocking { compose(widget, options, size) }.show(size)

/** More at once would only wait for each other, and could seem to hang. */
private val composing = Semaphore(4)

/** Composes a widget for each of [cases] in parallel, because that is the slow part, and keeps their order. */
fun <C> composeAll(cases: List<C>, compose: suspend (C) -> RemoteViews): List<Pair<C, RemoteViews>> = runBlocking {
    cases.map { it to async(Dispatchers.Default) { composing.withPermit { compose(it) } } }.map { (case, views) -> case to views.await() }
}

/** Checks every style at every size. Widgets are composed in parallel, because that is the slow part. */
fun <T : WidgetOptions<T>> problemsInEveryStyle(
    widget: () -> GlanceAppWidget,
    options: T,
    sizes: List<DpSize>,
    styles: List<WidgetStyle> = TEST_STYLES,
    check: (View, DpSize) -> List<String>,
): List<String> = runBlocking {
    styles.flatMap { style -> sizes.map { style to it } }
        .map { (style, size) -> Triple(style, size, async(Dispatchers.Default) { composing.withPermit { compose(widget(), options.withStyle(style), size) } }) }
        .flatMap { (style, size, views) -> check(views.await().show(size), size).map { "$it at $size in ${style.short()}" } }
}

/** How far a view is from the left edge of the widget. */
fun View.leftOf(@IdRes id: Int): Int =
    Rect().also { (this as ViewGroup).offsetDescendantRectToMyCoords(findViewById(id), it) }.left

fun RemoteViews.show(size: DpSize, context: Context = io.github.hussainhacko_svg.tonal.context): View {
    lateinit var root: FrameLayout
    onMain {
        root = FrameLayout(context)
        // A package context starts from the system's configuration, so the wanted one is applied again.
        val launcher = context.asLauncher().createConfigurationContext(context.resources.configuration)
        root.layoutDirection = context.resources.configuration.layoutDirection
        root.addView(apply(launcher, root))
        root.layoutAt(size)
    }
    return root
}

fun View.layoutAt(size: DpSize) {
    val density = resources.displayMetrics.density
    val width = (size.width.value * density).toInt()
    val height = (size.height.value * density).toInt()
    measure(exactly(width), exactly(height))
    layout(0, 0, width, height)
}

private fun exactly(pixels: Int) = View.MeasureSpec.makeMeasureSpec(pixels, View.MeasureSpec.EXACTLY)

fun View.clockIn(@IdRes slot: Int): TextClock? = findViewById<View>(slot).findViewById(R.id.styled_text)

fun View.textIn(@IdRes slot: Int): TextView? = findViewById<View>(slot).findViewById(R.id.styled_text)

/** What is wrong with how the text fits, or null. */
fun TextView.clipping(): String? = when {
    layout.height > height -> "'$text' too tall: ${layout.height} > $height, ${layout.lineCount} lines of ${layout.width} in $width at ${textSize}px"
    (0 until layout.lineCount).any { layout.getLineWidth(it) > width } && lostInk() > 0 ->
        "'$text' loses ${lostInk()} pixels at the sides"
    layout.getLineEnd(layout.lineCount - 1) != text.length -> "'$text' cut off"
    else -> null
}

/**
 * How many pixels of text are clipped. Newer Android versions count some empty space around letters
 * as width, so a line that is too wide on paper can still be complete.
 */
private fun TextView.lostInk(): Int {
    fun ink(): Int {
        val bitmap = Bitmap.createBitmap(width + 2 * MARGIN, height, Bitmap.Config.ALPHA_8)
        draw(Canvas(bitmap).apply { translate(MARGIN.toFloat(), 0f) })
        val pixels = ByteArray(bitmap.byteCount).also { bitmap.copyPixelsToBuffer(ByteBuffer.wrap(it)) }
        return pixels.count { it.toInt() != 0 }
    }
    val clipped = ink()
    val radius = shadowRadius
    // TextView leaves room for a shadow, which moves the edge it clips at.
    setShadowLayer(MARGIN.toFloat(), 0f, 0f, Color.TRANSPARENT)
    val whole = ink()
    setShadowLayer(radius, 0f, 0f, Color.TRANSPARENT)
    return whole - clipped
}

private const val MARGIN = 20

private val alreadyFits = mutableSetOf<List<Any>>()

/** Shows [fields] for every weekday and month in each language, and reports what does not fit. */
fun View.dateClipping(@IdRes slot: Int, fields: String): List<String> {
    val clock = clockIn(slot) ?: return listOf("nothing in the slot")
    val texts = TEST_LOCALES.flatMap { locale ->
        val format = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, fields), locale)
        DATES.map(format::format)
    }.distinct()
    val problems = mutableListOf<String>()
    onMain {
        for (text in texts) {
            // Many styles lead to the same text in the same font, box and position.
            if (!alreadyFits.add(listOf(clock.typeface, clock.width, clock.height, clock.gravity, text))) continue
            // A quoted pattern shows as it is, so this stands in for another day.
            val pattern = "'" + text.replace("'", "''") + "'"
            if (clock.is24HourModeEnabled) clock.format24Hour = pattern else clock.format12Hour = pattern
            // The slot's size does not depend on its text, so only the text needs a new layout.
            clock.measure(exactly(clock.width), exactly(clock.height))
            clock.layout(clock.left, clock.top, clock.right, clock.bottom)
            check(clock.text.toString() == text)
            clock.clipping()?.let {
                problems.add(it)
                alreadyFits.clear()
            }
        }
    }
    return problems
}

/** All visible text made by setStyledText. */
fun View.styledTexts(): List<TextView> = when {
    visibility != View.VISIBLE -> emptyList()
    this is TextView -> listOf(this)
    this is ViewGroup -> (0 until childCount).flatMap { getChildAt(it).styledTexts() }
    else -> emptyList()
}

fun Context.withLocale(locale: Locale): Context =
    createConfigurationContext(Configuration(resources.configuration).apply { setLocale(locale) })

/** Puts each of [samples] into this text's box, and reports what does not fit. */
fun TextView.clippingOf(samples: List<String>): List<String> {
    val problems = mutableListOf<String>()
    onMain {
        for (sample in samples) {
            if (!alreadyFits.add(listOf(typeface, width, height, gravity, maxLines, sample))) continue
            text = sample
            measure(exactly(width), exactly(height))
            layout(left, top, right, bottom)
            clipping()?.let {
                problems.add(it)
                alreadyFits.clear()
            }
        }
    }
    return problems
}
