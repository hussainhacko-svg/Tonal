package io.github.hussainhacko_svg.tonal.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.widgets.redrawWidgets
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // This screen restarts after a language change.
        lifecycleScope.launch { redrawWidgets(this@SettingsActivity) }
        setContent {
            TonalTheme {
                SettingsScreen(onBack = ::finish)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    Scaffold(topBar = { BackTopBar(R.string.settings, onBack) }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Section(R.string.settings_new_widgets, R.string.settings_new_widgets_text)
            OutlinedButton(onClick = { context.startActivity(Intent(context, DefaultStyleActivity::class.java)) }) {
                Text(stringResource(R.string.settings_edit_style))
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                HorizontalDivider()
                Section(R.string.settings_language, R.string.settings_language_text)
                OutlinedButton(
                    onClick = {
                        context.open(Intent(Settings.ACTION_APP_LOCALE_SETTINGS, "package:${context.packageName}".toUri()))
                    },
                ) {
                    Text(stringResource(R.string.settings_change_language))
                }
            }
            HorizontalDivider()
            Section(R.string.settings_privacy, R.string.settings_privacy_text)
            HorizontalDivider()
            Section(R.string.settings_weather, R.string.settings_weather_text)
            LinkText(R.string.credit_weather, R.string.url_open_meteo)
            LinkText(R.string.credit_places, R.string.url_geonames)
            LinkText(R.string.license_cc_by, R.string.url_cc_by)
            HorizontalDivider()
            Section(R.string.settings_about, R.string.settings_about_text)
            LinkText(R.string.source_code, R.string.url_source)
            LinkText(R.string.license_gpl, R.string.url_gpl)
            LinkText(R.string.license_apache, R.string.url_apache)
            Text(stringResource(R.string.version, version), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Section(@StringRes title: Int, @StringRes text: Int) {
    OptionTitle(stringResource(title))
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BackTopBar(@StringRes title: Int, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(stringResource(title)) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.back))
            }
        },
    )
}
