package io.github.hussainhacko_svg.tonal.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

/** A line of text that opens a web page. */
@Composable
fun LinkText(@StringRes text: Int, @StringRes url: Int) {
    val context = LocalContext.current
    val address = stringResource(url)
    Text(
        text = stringResource(text),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button) { context.open(Intent(Intent.ACTION_VIEW, address.toUri())) }
            .wrapContentHeight(Alignment.CenterVertically),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline,
    )
}

/** Opens another app, or does nothing on the rare phone without one that fits. */
internal fun Context.open(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // There is nothing useful to offer instead.
    }
}
