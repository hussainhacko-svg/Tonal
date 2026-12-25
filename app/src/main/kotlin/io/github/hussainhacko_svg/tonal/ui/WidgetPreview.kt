package io.github.hussainhacko_svg.tonal.ui

import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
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
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull

/** Composing many widgets at once can leave one waiting forever, inside Glance. */
private val composing = Semaphore(2)

/**
 * Draws the real widget, so that a preview cannot differ from what the launcher shows. A new [key]
 * draws it again, for widgets that show more than their [state]. [scale] shrinks the finished
 * drawing, to show in a small space what a larger widget looks like.
 */
@Composable
fun WidgetPreview(
    widget: GlanceAppWidget,
    state: Preferences,
    size: DpSize,
    modifier: Modifier = Modifier,
    key: Any? = null,
    scale: Float = 1f,
) {
    val context = LocalContext.current
    val description = stringResource(R.string.widget_preview)
    var views by remember { mutableStateOf<RemoteViews?>(null) }
    LaunchedEffect(widget, state, size, key) {
        composeWidget(context, widget, state, size)?.let { views = it }
    }
    Box(modifier.size(size * scale), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = ::PreviewFrame,
            modifier = Modifier.requiredSize(size).scale(scale).semantics { contentDescription = description },
            update = { it.show(views) },
        )
    }
}

/** Null if Glance keeps hanging. */
internal suspend fun composeWidget(context: Context, widget: GlanceAppWidget, state: Preferences, size: DpSize): RemoteViews? =
    composing.withPermit {
        (1..3).firstNotNullOfOrNull {
            withTimeoutOrNull(5_000) { widget.compose(context, size = size, state = state) }
        }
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
