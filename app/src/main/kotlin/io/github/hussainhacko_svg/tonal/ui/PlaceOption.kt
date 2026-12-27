package io.github.hussainhacko_svg.tonal.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.data.FoundPlace
import io.github.hussainhacko_svg.tonal.data.LocationFinder
import io.github.hussainhacko_svg.tonal.data.OpenMeteo
import io.github.hussainhacko_svg.tonal.data.Place
import io.github.hussainhacko_svg.tonal.data.WeatherProvider
import io.github.hussainhacko_svg.tonal.data.WeatherRepository
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Long enough to type the next letter, so that not every letter is searched for. */
private const val TYPING_PAUSE_MILLIS = 500L

/** Shorter names find nothing useful. */
private const val MIN_QUERY = 2

private sealed interface Search {
    data object None : Search
    data object Running : Search
    data object Failed : Search
    data class Done(val places: List<FoundPlace>) : Search
}

/** Lets people search for a city or, if they want, use their approximate location. */
@Composable
fun PlaceOption(place: Place?, provider: WeatherProvider = OpenMeteo, onSelect: (Place) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val language = LocalLocale.current.platformLocale.language
    var findingLocation by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var search by remember(query, language) { mutableStateOf<Search>(Search.None) }

    fun select(chosen: Place) {
        findingLocation = false
        query = ""
        focus.clearFocus()
        onSelect(chosen)
        // For the preview, and so that the widget has something to show at once.
        scope.launch { WeatherRepository(context, provider).refresh(chosen, manual = true) }
    }

    LaunchedEffect(query, language) {
        val name = query.trim()
        if (name.length < MIN_QUERY) {
            search = Search.None
            return@LaunchedEffect
        }
        delay(TYPING_PAUSE_MILLIS)
        search = Search.Running
        search = try {
            Search.Done(provider.search(name, language))
        } catch (_: IOException) {
            Search.Failed
        }
    }

    OptionTitle(stringResource(R.string.option_place))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (place == null) stringResource(R.string.place_none) else place.name ?: stringResource(R.string.my_location),
            style = MaterialTheme.typography.bodyLarge,
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().testTag("city"),
            label = { Text(stringResource(R.string.place_search)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        )
        when (val state = search) {
            Search.None -> Unit
            Search.Running -> Note(R.string.place_searching)
            Search.Failed -> Note(R.string.place_search_failed)
            is Search.Done -> {
                if (state.places.isEmpty()) Note(R.string.place_not_found)
                state.places.forEach { found -> FoundPlaceRow(found) { select(found.place) } }
            }
        }
        MyLocationButton(findingLocation, { findingLocation = it }, ::select)
        LinkText(R.string.credit_weather, R.string.url_open_meteo)
    }
}

@Composable
private fun FoundPlaceRow(found: FoundPlace, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(found.place.name.orEmpty(), style = MaterialTheme.typography.bodyLarge)
        if (found.region.isNotEmpty()) {
            Text(
                text = found.region,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Explains why before Android asks for permission. City search keeps working if the answer is no. */
@Composable
private fun MyLocationButton(finding: Boolean, onFindingChange: (Boolean) -> Unit, onFound: (Place) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val select by rememberUpdatedState(onFound)
    var isExplaining by rememberSaveable { mutableStateOf(false) }
    // Not saved, because rotating the phone also ends the search it is about.
    var message by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(finding, lifecycle) {
        if (!finding) return@LaunchedEffect
        message = null
        val place = LocationFinder.find(context, lifecycle)
        onFindingChange(false)
        if (place == null) message = R.string.location_not_found else select(place)
    }

    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isAllowed ->
        if (isAllowed) onFindingChange(true) else message = R.string.location_denied
    }
    OutlinedButton(
        onClick = { if (LocationFinder.isAllowed(context)) onFindingChange(true) else isExplaining = true },
        enabled = !finding,
    ) {
        Text(stringResource(R.string.use_my_location))
    }
    if (finding) Note(R.string.location_finding) else message?.let { Note(it) }
    if (isExplaining) {
        AlertDialog(
            onDismissRequest = { isExplaining = false },
            title = { Text(stringResource(R.string.use_my_location)) },
            text = { Text(stringResource(R.string.location_reason)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        isExplaining = false
                        askPermission.launch(LocationFinder.PERMISSION)
                    },
                ) {
                    Text(stringResource(R.string.next))
                }
            },
            dismissButton = {
                TextButton(onClick = { isExplaining = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun Note(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
