package io.github.hussainhacko_svg.tonal.ui

import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.viewinterop.AndroidView
import androidx.datastore.preferences.core.Preferences
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.compose
import io.github.hussainhacko_svg.tonal.R

/**
 * Draws the real widget, so that a preview cannot differ from what the launcher shows. A new [key]
 * draws it again, for widgets that show more than their [state].
 */
@Composable
fun WidgetPreview(
    widget: GlanceAppWidget,
    state: Preferences,
    size: DpSize,
    modifier: Modifier = Modifier,
    key: Any? = null,
) {
    val context = LocalContext.current
    val description = stringResource(R.string.widget_preview)
    var views by remember { mutableStateOf<RemoteViews?>(null) }
    LaunchedEffect(widget, state, size, key) {
        views = widget.compose(context, size = size, state = state)
    }
    AndroidView(
        factory = ::PreviewFrame,
        modifier = modifier.size(size).semantics { contentDescription = description },
        update = { it.show(views) },
    )
}

private class PreviewFrame(context: Context) : FrameLayout(context) {
    private var shown: RemoteViews? = null

    init {
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }

    fun show(views: RemoteViews?) {
        if (views == null || views === shown) return
        shown = views
        removeAllViews()
        addView(views.apply(context.asLauncher(), this))
    }

    // The preview is only for looking at, so taps must not open the clock app.
    override fun onInterceptTouchEvent(event: MotionEvent) = true
}

/**
 * Launchers draw widgets in a restricted context, where some things that work in the app do not,
 * such as bundled fonts. Drawing the same way here keeps previews and tests honest.
 */
internal fun Context.asLauncher(): Context = createPackageContext(packageName, Context.CONTEXT_RESTRICTED)
