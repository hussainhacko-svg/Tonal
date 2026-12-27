package io.github.hussainhacko_svg.tonal.widgets.weather

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.net.toUri
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.WeatherRecord
import io.github.hussainhacko_svg.tonal.data.WeatherRepository
import io.github.hussainhacko_svg.tonal.data.WeatherStore
import io.github.hussainhacko_svg.tonal.design.StyledIcon
import io.github.hussainhacko_svg.tonal.design.StyledText
import io.github.hussainhacko_svg.tonal.design.WidgetAlignment
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.widgets.AppLocale
import io.github.hussainhacko_svg.tonal.widgets.TonalWidget
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

/** The least height for a line of text. Arabic needs the most. */
internal val MIN_LINE = 14.dp

private val MIN_MESSAGE_WIDTH = 60.dp

/** Smaller than any weather widget could be before one cell was possible, so older widgets stay the same. */
internal fun isTiny(size: DpSize) = size.width < 110.dp || size.height < 40.dp

private val SAMPLE_PLACE = Place.at(name = null, 0.0, 0.0)

/** What the two weather widgets have in common: getting the weather, and saying so when there is none. */
abstract class WeatherWidget<T : WeatherOptions<T>>(
    private val configActivity: String,
    private val readOptions: (Preferences) -> T,
) : TonalWidget() {
    /** Draws weather that is known. [space] is the room inside the widget's padding. */
    @Composable
    internal abstract fun Content(options: T, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize)

    override suspend fun pictureContent(context: Context, state: Preferences): @Composable (Preferences) -> Unit {
        val store = WeatherStore(context)
        val record = readPlace(state)?.let { store.record(it).first() }
        return drawing(context, null, store) { record }
    }

    override suspend fun content(context: Context, appWidgetId: Int?): @Composable (Preferences) -> Unit {
        val store = WeatherStore(context)
        // A placed widget can change places during composition.
        val records = store.records().first()
        return drawing(context, appWidgetId, store) { records[it.key] }
    }

    private fun drawing(
        context: Context,
        appWidgetId: Int?,
        store: WeatherStore,
        initial: (Place) -> WeatherRecord?,
    ): @Composable (Preferences) -> Unit {
        AppLocale.refresh(context)
        WeatherClock.refresh()
        return { state ->
            val options = readOptions(state)
            val place = options.place
            val initialRecord = place?.let(initial)
            val record = if (appWidgetId == null) {
                initialRecord
            } else {
                // Discard the previous city's reading immediately, before the new flow emits.
                key(place) {
                    remember { place?.let(store::record) ?: flowOf(null) }.collectAsState(initialRecord).value
                }
            }
            val updating = place != null && WeatherRepository.isUpdating(place)
            val view = weatherView(place, record, updating, WeatherClock.now)
            val hasNoPlace = view == WeatherView.NoPlace
            // A preview shows what the widget is for. Only a real widget can ask for a place.
            val shown = if (hasNoPlace && appWidgetId == null && previewsUseSample) sample(WeatherClock.now) else view
            val onClick = if (hasNoPlace) openConfig(context, appWidgetId ?: 0) else refreshIntent(context)
            WeatherContent(options, shown, onClick, AppLocale.current)
        }
    }

    @Composable
    private fun WeatherContent(options: T, view: WeatherView, onClick: PendingIntent, locale: Locale) {
        val context = LocalContext.current
        // One cell needs all its room, whatever the text size.
        val style = if (isTiny(LocalSize.current)) options.style.copy(textSize = 100) else options.style
        WidgetSurface(style, onClick) { space ->
            when (view) {
                is WeatherView.Ready -> CompositionLocalProvider(LocalWeatherPictures provides options.pictures) {
                    Content(options, view, WeatherTexts(context, locale, options, view), space)
                }
                WeatherView.NoPlace -> Message(R.string.weather_no_place, options.style, space, locale, maxLines = 2)
                WeatherView.Loading -> Message(R.string.loading, options.style, space, locale, maxLines = 1)
                WeatherView.Unavailable -> Message(R.string.weather_unavailable, options.style, space, locale)
            }
        }
    }

    /** Opens this widget's options. The address makes the intent different for each widget. */
    private fun openConfig(context: Context, appWidgetId: Int): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent().setComponent(ComponentName(context.packageName, configActivity))
            .setData("tonal://widget/$appWidgetId".toUri())
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        /** Tests turn this off to see the message instead. */
        internal var previewsUseSample = true

        private fun sample(now: Long) = weatherView(SAMPLE_PLACE, WeatherRecord(sampleWeather(now)), isUpdating = false, now)
    }
}

/** [locale] is only there so that a new language draws the message again. */
@Suppress("UNUSED_PARAMETER")
@Composable
private fun Message(@StringRes message: Int, style: WidgetStyle, space: DpSize, locale: Locale, maxLines: Int = 3) {
    // Limited, because text fills its space and a message should not shout.
    val picture = when (message) {
        R.string.weather_no_place -> R.drawable.ic_place
        R.string.weather_unavailable -> R.drawable.ic_retry
        else -> null
    }
    if (space.width < MIN_MESSAGE_WIDTH) {
        // Words would be cut off. Tapping does what the picture shows.
        if (picture == null) {
            // Text fills its space, so without a limit the dots would be wider than the widget.
            Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                StyledText("…", style, style.shownText, GlanceModifier.fillMaxWidth().height(min(space.height, 24.dp)), WidgetAlignment.Center)
            }
        } else {
            StyledIcon(picture, style, style.shownText, GlanceModifier.fillMaxSize())
        }
        return
    }
    val isRoomy = picture != null && space.height >= 100.dp
    val height = min(space.height, (if (isRoomy) 20.dp else 24.dp) * maxLines)
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = when (style.alignment) {
            WidgetAlignment.Start -> Alignment.Start
            WidgetAlignment.Center -> Alignment.CenterHorizontally
            WidgetAlignment.End -> Alignment.End
        },
    ) {
        if (isRoomy) {
            StyledIcon(picture, style, style.shownAccent, GlanceModifier.size(32.dp))
            Spacer(GlanceModifier.height(4.dp))
        }
        StyledText(
            text = LocalContext.current.getString(message),
            style = style,
            color = style.shownText,
            modifier = GlanceModifier.fillMaxWidth().height(height),
            lines = (height / MIN_LINE).toInt().coerceIn(1, maxLines),
        )
    }
}

/** Turns weather into the words and numbers that widgets show. */
internal class WeatherTexts(
    private val context: Context,
    private val locale: Locale,
    private val options: WeatherOptions<*>,
    private val view: WeatherView.Ready,
) {
    val place: String = when {
        options.place == null -> context.getString(R.string.sample_place)
        else -> options.place?.name ?: context.getString(R.string.my_location)
    }

    /** That the weather is old or being updated, or null when there is nothing to tell. */
    val note: String? = when {
        view.isUpdating -> context.getString(R.string.weather_updating)
        view.isOld -> context.getString(R.string.weather_updated, updatedAt())
        else -> null
    }

    /** Just the time of [note], for when there is hardly any space. */
    val shortNote: String? = if (view.isOld && !view.isUpdating) updatedAt() else note

    fun temperature(celsius: Double): String = options.unit.format(celsius, locale)

    /** Compact age for a one-cell widget, including a failed refresh within the first hour. */
    fun age(isShort: Boolean): String {
        val minutes = ((view.now - view.weather.fetchedAt) / 60_000L).coerceAtLeast(0)
        val (value, unit) = when {
            minutes < 60 -> minutes to R.string.age_minutes
            minutes < 48 * 60 -> minutes / 60 to R.string.age_hours
            else -> minutes / (24 * 60) to R.string.age_days
        }
        val age = context.getString(unit, NumberFormat.getIntegerInstance(locale).format(value))
        return if (isShort) age else context.getString(R.string.age_ago, age)
    }

    fun condition(code: Int): String = context.getString(WeatherCondition.of(code).label)

    /** Whole hours in the place's own time, such as "3 PM" or "15:00". */
    fun hour(time: Long): String =
        format(if (DateFormat.is24HourFormat(context)) "Hm" else "h", time, view.weather.zone)

    fun day(time: Long): String {
        fun date(millis: Long) = Instant.ofEpochMilli(millis).atZone(view.weather.zone).toLocalDate()
        return if (date(time) == date(view.now)) context.getString(R.string.today) else format("EEE", time, view.weather.zone)
    }

    /** In the user's own time, with the weekday unless it was today. */
    private fun updatedAt(): String {
        val zone = ZoneId.systemDefault()
        val updated = Instant.ofEpochMilli(view.weather.fetchedAt).atZone(zone).toLocalDate()
        val isToday = updated == Instant.ofEpochMilli(view.now).atZone(zone).toLocalDate()
        val time = if (DateFormat.is24HourFormat(context)) "Hm" else "hm"
        return format(if (isToday) time else "EEE$time", view.weather.fetchedAt, zone)
    }

    private fun format(fields: String, time: Long, zone: ZoneId): String =
        SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, fields), locale)
            .apply { timeZone = TimeZone.getTimeZone(zone) }
            .format(Date(time))
}
