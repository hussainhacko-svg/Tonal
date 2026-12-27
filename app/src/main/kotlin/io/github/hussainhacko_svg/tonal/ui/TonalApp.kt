package io.github.hussainhacko_svg.tonal.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R

private enum class AppTab(@param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    Widgets(R.string.tab_widgets, R.drawable.ic_look),
    Style(R.string.my_style, R.drawable.ic_color),
    Settings(R.string.settings, R.drawable.ic_settings),
}

/** The app itself: three screens, with a bar to change between them. */
@Composable
fun TonalApp() {
    var tab by rememberSaveable { mutableStateOf(AppTab.Widgets) }
    val states = rememberSaveableStateHolder()
    BackHandler(tab != AppTab.Widgets) { tab = AppTab.Widgets }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // A bar at the bottom would take too much of a phone on its side.
        val isLow = isLow
        Scaffold(
            bottomBar = {
                if (!isLow) {
                    NavigationBar {
                        AppTab.entries.forEach {
                            NavigationBarItem(it == tab, { tab = it }, { Icon(painterResource(it.icon), null) }, label = { Text(stringResource(it.label)) })
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(Modifier.fillMaxSize().padding(innerPadding)) {
                if (isLow) {
                    NavigationRail {
                        AppTab.entries.forEach {
                            NavigationRailItem(it == tab, { tab = it }, { Icon(painterResource(it.icon), null) }, label = { Text(stringResource(it.label)) })
                        }
                    }
                }
                // Each screen keeps its place when people come back to it.
                states.SaveableStateProvider(tab) {
                    when (tab) {
                        AppTab.Widgets -> GalleryScreen(Modifier.weight(1f))
                        AppTab.Style -> StyleScreen(Modifier.weight(1f))
                        AppTab.Settings -> SettingsScreen(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** One of the main screens: a large title, and tiles that scroll. */
@Composable
internal fun TabScreen(
    @StringRes title: Int,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FlowRow(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            action()
        }
        content()
    }
}

@Composable
internal fun CollectionButton(@StringRes title: Int, onClick: () -> Unit) {
    FilledTonalButton(onClick, Modifier.heightIn(min = 48.dp)) { Text(stringResource(title)) }
}
