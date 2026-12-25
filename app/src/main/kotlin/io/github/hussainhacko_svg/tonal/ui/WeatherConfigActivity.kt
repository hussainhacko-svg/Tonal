package io.github.hussainhacko_svg.tonal.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.datastore.preferences.core.Preferences
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.data.WeatherStore
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.CurrentWeatherWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastContent
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.ForecastWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.TemperatureUnit
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherLook
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherOptions
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherPictures
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherWidget
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherWidgetReceiver
import io.github.hussainhacko_svg.tonal.widgets.weather.WeatherWork
import io.github.hussainhacko_svg.tonal.widgets.weather.refreshWeatherNow
import kotlinx.coroutines.flow.flowOf

/** The place and unit, which both weather widgets ask for. */
abstract class WeatherConfigActivity<T : WeatherOptions<T>>(
    widget: WeatherWidget<T>,
    receiver: Class<out WeatherWidgetReceiver>,
    @StringRes title: Int,
    readOptions: (Preferences) -> T,
) : WidgetConfigActivity<T>(widget, receiver, title, readOptions) {
    override val ownPanels = listOf(Panel.Place, Panel.Look)

    override fun place(options: T) = options.place

    @Composable
    override fun OwnOptions(panel: Panel, options: T, onChange: (T) -> Unit) {
        if (panel == Panel.Place) {
            PlaceOption(options.place) { onChange(options.withPlace(it)) }
            ChoiceOption(R.string.option_unit, TemperatureUnit.entries, options.unit, { it.label }) {
                onChange(options.withUnit(it))
            }
            return
        }
        LookOptions(options, onChange)
        ChoiceOption(R.string.option_pictures, WeatherPictures.entries, options.pictures, { it.label }) {
            onChange(options.withPictures(it))
        }
    }

    /** Choices about the look, besides the pictures. */
    @Composable
    protected abstract fun LookOptions(options: T, onChange: (T) -> Unit)

    /** The preview shows the real weather as soon as it is there. */
    @Composable
    override fun previewKey(options: T): Any? {
        val place = options.place
        val record by remember(place) { place?.let(WeatherStore(this)::record) ?: flowOf(null) }.collectAsState(null)
        return record
    }

    override fun onSaved() {
        WeatherWork.sync(this)
        refreshWeatherNow(this)
    }
}

class CurrentWeatherConfigActivity : WeatherConfigActivity<CurrentWeatherOptions>(
    widget = CurrentWeatherWidget(),
    receiver = CurrentWeatherReceiver::class.java,
    title = R.string.current_weather_name,
    readOptions = CurrentWeatherOptions::from,
) {
    @Composable
    override fun lookPicture(options: CurrentWeatherOptions) = painterResource(options.look.picture)

    @Composable
    override fun LookOptions(options: CurrentWeatherOptions, onChange: (CurrentWeatherOptions) -> Unit) {
        LookOption(
            title = null,
            choices = WeatherLook.entries,
            selected = options.look,
            label = { it.label },
            picture = { painterResource(it.picture) },
            style = options.style,
        ) {
            onChange(options.copy(look = it))
        }
    }
}

private val WeatherLook.picture: Int
    get() = when (this) {
        WeatherLook.Standard -> R.drawable.weather_pick_standard
        WeatherLook.Temperature -> R.drawable.weather_pick_temperature
        WeatherLook.Picture -> R.drawable.weather_pick_picture
        WeatherLook.Card -> R.drawable.weather_pick_card
    }

class ForecastConfigActivity : WeatherConfigActivity<ForecastOptions>(
    widget = ForecastWidget(),
    receiver = ForecastReceiver::class.java,
    title = R.string.forecast_name,
    readOptions = ForecastOptions::from,
) {
    @Composable
    override fun LookOptions(options: ForecastOptions, onChange: (ForecastOptions) -> Unit) {
        ChoiceOption(R.string.option_forecast, ForecastContent.entries, options.content, { it.label }) {
            onChange(options.copy(content = it))
        }
    }
}
