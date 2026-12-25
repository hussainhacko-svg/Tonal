package io.github.hussainhacko_svg.tonal.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.text.BidiFormatter
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.hussainhacko_svg.tonal.R

/** The language, and what people should know about their data and the app. */
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val versionName = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    // Without this, Arabic shows the parts of the version in the wrong order.
    val version = BidiFormatter.getInstance().unicodeWrap(versionName)
    TabScreen(R.string.settings, modifier) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Section(R.string.settings_language, R.string.settings_language_text, colors.secondaryContainer, colors.onSecondaryContainer) {
                Button(
                    onClick = { context.open(Intent(Settings.ACTION_APP_LOCALE_SETTINGS, "package:${context.packageName}".toUri())) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.settings_change_language))
                }
            }
        }
        Section(R.string.settings_privacy, R.string.settings_privacy_text, colors.tertiaryContainer, colors.onTertiaryContainer)
        Section(R.string.settings_weather, R.string.settings_weather_text) {
            Column {
                LinkText(R.string.credit_weather, R.string.url_open_meteo)
                LinkText(R.string.credit_places, R.string.url_geonames)
                LinkText(R.string.license_cc_by, R.string.url_cc_by)
            }
        }
        Section(R.string.settings_about, R.string.settings_about_text) {
            Column {
                LinkText(R.string.source_code, R.string.url_source)
                LinkText(R.string.license_gpl, R.string.url_gpl)
                LinkText(R.string.license_apache, R.string.url_apache)
            }
            Text(stringResource(R.string.version, version), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Section(
    @StringRes title: Int,
    @StringRes text: Int,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(32.dp), color = color, contentColor = contentColor) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OptionTitle(stringResource(title))
            Text(stringResource(text), style = MaterialTheme.typography.bodyMedium)
            actions()
        }
    }
}
