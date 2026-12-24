package io.github.hussainhacko_svg.tonal.widgets.weather

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.net.toUri
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.WeatherRecord
import io.github.hussainhacko_svg.tonal.data.WeatherRepository
import io.github.hussainhacko_svg.tonal.data.WeatherStore
import io.github.hussainhacko_svg.tonal.design.StyledText
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.design.WidgetSurface
import io.github.hussainhacko_svg.tonal.widgets.AppLocale
import io.github.hussainhacko_svg.tonal.widgets.loadWidgetState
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

private val SAMPLE_PLACE = Place.at(name = null, 0.0, 0.0)

/** What the two weather widgets have in common: getting the weather, and saying so when there is none. */
abstract class WeatherWidget<T : WeatherOptions<T>>(
    private val configActivity: String,
    private val readOptions: (Preferences) -> T,
) : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    /** Draws weather that is known. [space] is the room inside the widget's padding. */
    @Composable
    internal abstract fun Content(options: T, view: WeatherView.Ready, texts: WeatherTexts, space: DpSize)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialState = loadWidgetState(context, id)
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val store = WeatherStore(context)
        // For every place, because the widget may switch to another one while it is being drawn.
        val initialRecords = store.records().first()
        AppLocale.refresh(context)
        WeatherClock.refresh()
        provideContent {
            val state = currentState<Preferences>().takeIf { it.asMap().isNotEmpty() } ?: initialState
            val options = readOptions(state)
            val place = options.place
            val record by remember(place) { place?.let(store::record) ?: flowOf(null) }
                .collectAsState(place?.let { initialRecords[it.key] })
            val view = weatherView(place, record, WeatherRepository.updating, WeatherClock.now)
            val hasNoPlace = view == WeatherView.NoPlace
            // A preview shows what the widget is for. Only a real widget can ask for a place.
            val shown = if (hasNoPlace && appWidgetId <= 0 && previewsUseSample) sample(WeatherClock.now) else view
            val onClick = if (hasNoPlace) openConfig(context, appWidgetId) else refreshIntent(context)
            WeatherContent(options, shown, onClick, AppLocale.current)
        }
    }

    @Composable
    private fun WeatherContent(options: T, view: WeatherView, onClick: PendingIntent, locale: Locale) {
        val context = LocalContext.current
        WidgetSurface(options.style, onClick) { space ->
            when (view) {
                is WeatherView.Ready -> Content(options, view, WeatherTexts(context, locale, options, view), space)
                WeatherView.NoPlace -> Message(R.string.weather_no_place, options.style, space, locale)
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
    val height = min(space.height, 24.dp * maxLines)
    Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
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
