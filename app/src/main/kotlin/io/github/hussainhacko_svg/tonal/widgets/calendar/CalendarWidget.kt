package io.github.hussainhacko_svg.tonal.widgets.calendar

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.icu.util.Calendar
import android.text.format.DateFormat
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.annotation.LayoutRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import androidx.glance.layout.width
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.StyledText
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetColor
import io.github.hussainhacko_svg.tonal.design.WidgetFont
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.widgets.LocalizedWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.SystemLocale
import io.github.hussainhacko_svg.tonal.widgets.TonalWidget
import io.github.hussainhacko_svg.tonal.widgets.date.openCalendar
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.TextStyle
import java.util.Locale

class CalendarReceiver : LocalizedWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CalendarWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action in listOf(NewDayAlarm.ACTION, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED)) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, CalendarReceiver::class.java))
            if (ids.isNotEmpty()) onUpdate(context, manager, ids)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        Today.refresh()
        NewDayAlarm.sync(context)
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        NewDayAlarm.sync(context)
    }
}

class CalendarWidget : TonalWidget() {
    override suspend fun content(context: Context, appWidgetId: Int?): @Composable (Preferences) -> Unit {
        Today.refresh()
        return { state -> CalendarContent(CalendarOptions.from(state), Today.current, SystemLocale.current) }
    }
}

/** Everything that the parts of a calendar need to draw themselves. */
private class CalendarDrawing(
    val context: Context,
    val options: CalendarOptions,
    val today: LocalDate,
    val locale: Locale,
    val onClick: PendingIntent,
) {
    val style: WidgetStyle = options.style
    val firstDay: DayOfWeek = options.firstDay.day ?: firstDayIn(locale)
    private val numbers = NumberFormat.getIntegerInstance(locale)
    private val paint = Paint().apply {
        textSize = 100f
        typeface = Typeface.create(options.style.font.familyName, Typeface.NORMAL)
    }

    fun number(day: Int): String = numbers.format(day)

    fun format(fields: String): String =
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, fields), locale)
            // Otherwise the year would have other digits than the days.
            .withDecimalStyle(DecimalStyle.of(locale)).format(today)

    fun widthOf(text: String): Float = paint.measureText(text) / 100

    val numberWidth: Float = (1..31).maxOf { widthOf(number(it)) }

    /** The month with its year, or alone where that would not fit. */
    fun month(width: Dp): String = format("yyyyLLLL").takeIf { SMALLEST_TEXT * 1.2f * widthOf(it) <= width } ?: format("LLLL")

    /** Short names where they fit, otherwise single letters. */
    fun weekdayNames(width: Dp, textSize: Dp): List<String> {
        val days = List(DAYS) { firstDay.plus(it.toLong()) }
        val short = days.map { it.getDisplayName(TextStyle.SHORT_STANDALONE, locale) }
        val fits = short.all { textSize * widthOf(it) <= width * 0.92f }
        return if (fits) short else days.map { it.getDisplayName(TextStyle.NARROW_STANDALONE, locale) }
    }
}

private fun firstDayIn(locale: Locale): DayOfWeek =
    // Counts from Sunday, java.time from Monday.
    DayOfWeek.of((Calendar.getInstance(locale).firstDayOfWeek + 5) % DAYS + 1)

@Composable
private fun CalendarContent(options: CalendarOptions, today: LocalDate, locale: Locale) {
    val context = LocalContext.current
    val onClick = openCalendar(context)
    val drawing = CalendarDrawing(context, options, today, locale, onClick)
    WidgetSurface(options.style, onClick) { space ->
        when (arrangement(options.look, space, drawing.numberWidth)) {
            Arrangement.TodayBeside -> Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                val width = space.width * TODAY_WIDTH
                TodayColumn(drawing, DpSize(width - 12.dp, space.height.coerceAtMost(width * 1.5f)), showsMonth = true)
                Spacer(GlanceModifier.width(12.dp))
                MonthGrid(drawing, DpSize(space.width - width, space.height))
            }
            Arrangement.TodayAbove -> Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                val height = space.height * TODAY_HEIGHT
                TodayRow(drawing, DpSize(space.width, height - 8.dp))
                Spacer(GlanceModifier.height(8.dp))
                MonthGrid(drawing, DpSize(space.width, space.height - height))
            }
            Arrangement.Month -> Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                val title = if (hasRoomForTitle(space, drawing.numberWidth)) titleHeight(space) else 0.dp
                if (title > 0.dp) Title(drawing, space.width, title)
                MonthGrid(drawing, DpSize(space.width, space.height - title))
            }
            Arrangement.Week -> Week(drawing, space)
            Arrangement.Today -> when {
                space.height >= 52.dp || space.width < space.height * 2 || space.height * 0.8f < LOWEST_LINE -> TodayColumn(drawing, space, showsMonth = false)
                else -> TodayRow(drawing, space)
            }
        }
    }
}

@Composable
private fun Title(drawing: CalendarDrawing, width: Dp, height: Dp) {
    val style = drawing.style
    StyledText(drawing.month(width), style, style.shownText, GlanceModifier.fillMaxWidth().height(height))
}

/** The weekday, the number and, with [showsMonth], the month. In very little space, only the number. */
@Composable
private fun TodayColumn(drawing: CalendarDrawing, size: DpSize, showsMonth: Boolean) {
    val style = drawing.style
    val line = (size.height * if (showsMonth) 0.22f else 0.3f).takeIf { it >= LOWEST_LINE } ?: 0.dp
    Column(GlanceModifier.size(size.width, size.height)) {
        if (line > 0.dp) StyledText(drawing.format("EEEE"), style, style.shownAccent, GlanceModifier.fillMaxWidth().height(line))
        StyledText(
            text = drawing.number(drawing.today.dayOfMonth),
            style = style,
            color = style.shownText,
            modifier = GlanceModifier.fillMaxWidth().height(size.height - line * if (showsMonth) 2 else 1),
        )
        if (showsMonth && line > 0.dp) {
            StyledText(drawing.format("LLLL"), style, style.shownAccent, GlanceModifier.fillMaxWidth().height(line))
        }
    }
}

/** The number, then the weekday above the month, or alone in little height. */
@Composable
private fun TodayRow(drawing: CalendarDrawing, size: DpSize) {
    val style = drawing.style
    val number = (size.height * 1.3f).coerceAtMost(size.width * 0.4f)
    val words = GlanceModifier.width(size.width - number - 6.dp)
    Row(GlanceModifier.size(size.width, size.height), verticalAlignment = Alignment.CenterVertically) {
        StyledText(
            drawing.number(drawing.today.dayOfMonth), style, style.shownText,
            GlanceModifier.size(number, size.height), WidgetAlignment.End,
        )
        Spacer(GlanceModifier.width(6.dp))
        if (size.height < 36.dp) {
            StyledText(drawing.format("EEEE"), style, style.shownAccent, words.height(size.height * 0.8f), WidgetAlignment.Start)
        } else {
            Column(words) {
                StyledText(drawing.format("EEEE"), style, style.shownText, GlanceModifier.fillMaxWidth().height(size.height * 0.46f), WidgetAlignment.Start)
                StyledText(drawing.month(size.width - number - 6.dp), style, style.shownAccent, GlanceModifier.fillMaxWidth().height(size.height * 0.4f), WidgetAlignment.Start)
            }
        }
    }
}

@Composable
private fun MonthGrid(drawing: CalendarDrawing, space: DpSize) {
    val rows = monthWeeks(drawing.today, drawing.firstDay).size + 1
    // Weeks further apart would no longer look like one month.
    val height = space.height.coerceAtMost(space.width / DAYS * 1.4f * rows)
    AndroidRemoteViews(monthViews(drawing, DpSize(space.width, height)), GlanceModifier.fillMaxWidth().height(height))
}

private fun monthViews(drawing: CalendarDrawing, space: DpSize): RemoteViews {
    val style = drawing.style
    val today = drawing.today.dayOfMonth
    val weeks = monthWeeks(drawing.today, drawing.firstDay)
    val cell = monthCell(space, weeks.size)
    val textSize = dayTextSize(cell, drawing.numberWidth)
    val nameSize = nameTextSize(textSize * 0.88f, cell.height)
    val circle = min(cell.width, cell.height).coerceAtMost(textSize * 1.75f)
    val dot = circle * 0.42f
    val tile = DpSize(cell.width - 3.dp, cell.height - 3.dp)

    fun day(day: Int?): RemoteViews = when {
        day == null -> dayViews(drawing, "", style.shownText, textSize)
        drawing.options.look == CalendarLook.Tiles -> {
            val fill = if (day == today) style.shownAccent else style.panel
            dayViews(drawing, drawing.number(day), if (day == today) style.onAccent else style.shownText, textSize)
                .shape(drawing, R.drawable.calendar_tile, fill, tile)
        }
        day == today -> dayViews(drawing, drawing.number(day), style.onAccent, textSize)
            .shape(drawing, R.drawable.calendar_circle, style.shownAccent, DpSize(circle, circle))
        drawing.options.look == CalendarLook.Dots -> dayViews(drawing, "", style.shownText, textSize)
            .shape(drawing, if (day < today) R.drawable.calendar_circle else R.drawable.calendar_ring, style.shownText, DpSize(dot, dot))
        else -> dayViews(drawing, drawing.number(day), style.shownText, textSize)
    }

    return views(drawing, R.layout.calendar_grid).apply {
        setOnClickPendingIntent(R.id.calendar_grid, drawing.onClick)
        // Launchers put updates into the views they already have.
        removeAllViews(R.id.calendar_grid)
        val names = drawing.weekdayNames(cell.width, nameSize)
        addView(R.id.calendar_grid, row(drawing, names.map { dayViews(drawing, it, style.shownAccent, nameSize) }))
        weeks.forEach { week -> addView(R.id.calendar_grid, row(drawing, week.map(::day))) }
    }
}

/** This week in one row, below the month or, with more room, below today. */
@Composable
private fun Week(drawing: CalendarDrawing, space: DpSize) {
    // Taller days would look stretched.
    val most = space.width / DAYS * 2
    val spare = space.height - most - GAP
    val header = when {
        spare >= 52.dp -> spare.coerceAtMost(80.dp)
        space.height >= 76.dp -> (space.height * 0.24f).coerceAtMost(34.dp)
        else -> 0.dp
    }
    val height = (space.height - if (header > 0.dp) header + GAP else 0.dp).coerceAtMost(most)
    Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        if (header > 34.dp) TodayRow(drawing, DpSize(space.width, header)) else if (header > 0.dp) Title(drawing, space.width, header)
        if (header > 0.dp) Spacer(GlanceModifier.height(GAP))
        AndroidRemoteViews(weekViews(drawing, DpSize(space.width, height)), GlanceModifier.fillMaxWidth().height(height))
    }
}

private val GAP = 8.dp

/** Arabic words do not fit in less, even in the smallest text. */
private val LOWEST_LINE = 14.dp

private fun weekViews(drawing: CalendarDrawing, space: DpSize): RemoteViews {
    val style = drawing.style
    val width = space.width / DAYS
    // The ends of the pill curve, so the text stays away from them.
    val textSize = dayTextSize(DpSize(width, space.height * 0.44f), drawing.numberWidth)
    val nameSize = nameTextSize(textSize * 0.78f, space.height * 0.44f)
    val names = drawing.weekdayNames(width * 0.85f, nameSize)
    val days = weekOf(drawing.today, drawing.firstDay).mapIndexed { index, date ->
        val isToday = date == drawing.today
        views(drawing, R.layout.calendar_week_day).apply {
            if (isToday) shape(drawing, R.drawable.calendar_pill, style.shownAccent, DpSize(width - 2.dp, space.height))
            addView(R.id.calendar_grid, row(drawing, listOf(dayViews(drawing, names[index], if (isToday) style.onAccent else style.shownAccent, nameSize))))
            addView(R.id.calendar_grid, row(drawing, listOf(dayViews(drawing, drawing.number(date.dayOfMonth), if (isToday) style.onAccent else style.shownText, textSize))))
            val inset = (space.height.value * 0.06f * drawing.context.resources.displayMetrics.density).toInt()
            setViewPadding(R.id.calendar_grid, 0, inset, 0, inset)
        }
    }
    return views(drawing, R.layout.calendar_grid).apply {
        setOnClickPendingIntent(R.id.calendar_grid, drawing.onClick)
        // Launchers put updates into the views they already have.
        removeAllViews(R.id.calendar_grid)
        addView(R.id.calendar_grid, row(drawing, days))
    }
}

private fun views(drawing: CalendarDrawing, @LayoutRes layout: Int) = RemoteViews(drawing.context.packageName, layout)

private fun row(drawing: CalendarDrawing, cells: List<RemoteViews>) = views(drawing, R.layout.calendar_row).apply {
    cells.forEach { addView(R.id.calendar_row, it) }
}

private fun dayViews(drawing: CalendarDrawing, text: String, color: WidgetColor, size: Dp) =
    views(drawing, drawing.style.font.dayLayout).apply {
        setTextViewText(R.id.calendar_text, text)
        setTextViewTextSize(R.id.calendar_text, TypedValue.COMPLEX_UNIT_DIP, size.value)
        color.applyTo(this, R.id.calendar_text, "setTextColor", drawing.style.swapsInDark)
    }

private fun RemoteViews.shape(drawing: CalendarDrawing, @DrawableRes shape: Int, color: WidgetColor, size: DpSize) = apply {
    setViewVisibility(R.id.calendar_shape, View.VISIBLE)
    setImageViewResource(R.id.calendar_shape, shape)
    setViewLayoutWidth(R.id.calendar_shape, size.width.value, TypedValue.COMPLEX_UNIT_DIP)
    setViewLayoutHeight(R.id.calendar_shape, size.height.value, TypedValue.COMPLEX_UNIT_DIP)
    color.applyTo(this, R.id.calendar_shape, "setColorFilter", drawing.style.swapsInDark)
}

private val WidgetFont.dayLayout: Int
    get() = when (this) {
        WidgetFont.Phone -> R.layout.calendar_day_phone
        WidgetFont.Heavy -> R.layout.calendar_day_heavy
        WidgetFont.Light -> R.layout.calendar_day_light
        WidgetFont.Condensed -> R.layout.calendar_day_condensed
        WidgetFont.Serif -> R.layout.calendar_day_serif
        WidgetFont.Mono -> R.layout.calendar_day_mono
    }
