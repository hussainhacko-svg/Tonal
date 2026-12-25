package io.github.hussainhacko_svg.tonal.ui

import android.content.Context
import android.content.res.Configuration
import android.util.LruCache
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.viewinterop.AndroidView
import androidx.datastore.preferences.core.Preferences
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import io.github.hussainhacko_svg.tonal.widgets.TonalWidget
import kotlinx.coroutines.flow.conflate

/**
 * Draws the real widget, so that a preview cannot differ from what the launcher shows. A new [key]
 * draws it again, for widgets that show more than their [state]. [scale] shrinks the finished
 * drawing, to show in a small space what a larger widget looks like.
 */
@Composable
fun WidgetPreview(
    widget: TonalWidget,
    state: Preferences,
    size: DpSize,
    modifier: Modifier = Modifier,
    key: Any? = null,
    scale: Float = 1f,
) {
    val context = LocalContext.current
    val description = stringResource(R.string.widget_preview)
    val drawing = Drawing(widget.javaClass, state, size, LocalConfiguration.current)
    var views by remember { mutableStateOf(DRAWN[drawing]) }
    val latest by rememberUpdatedState(Request(widget, context, drawing, key))
    LaunchedEffect(Unit) {
        // Finishes each drawing and then skips to the newest. Starting over on every change would
        // show nothing new while a slider moves, on a phone that draws slower than the finger moves.
        snapshotFlow { latest }.conflate().collect { (widget, context, drawing) ->
            views = DRAWN[drawing] ?: views
            // Also when it is there already, because the time or the battery may have changed.
            views = widget.picture(context, drawing.state, drawing.size).also { DRAWN.put(drawing, it) }
        }
    }
    Box(modifier.size(size * scale), contentAlignment = Alignment.Center) {
        if (views == null) Placeholder(WidgetStyle.from(state), Modifier.size(size * scale), scale)
        AndroidView(
            factory = ::PreviewFrame,
            modifier = Modifier.requiredSize(size).scale(scale).semantics { contentDescription = description },
            update = { it.show(views) },
        )
    }
}

/** The widget's own background, so that a picture that is not ready yet does not leave a hole. */
@Composable
private fun Placeholder(style: WidgetStyle, modifier: Modifier, scale: Float) {
    val color = style.shown(style.background)
    val corner = dimensionResource(style.corners.radius) * scale
    Box(modifier.clip(RoundedCornerShape(corner)).background(color.copy(alpha = style.opacity / 100f)))
}

private data class Drawing(val widget: Class<*>, val state: Preferences, val size: DpSize, val configuration: Configuration)

private data class Request(val widget: TonalWidget, val context: Context, val drawing: Drawing, val key: Any?)

/** Pictures seen lately, to show at once when they come back. */
private val DRAWN = LruCache<Drawing, RemoteViews>(24)

private class PreviewFrame(context: Context) : FrameLayout(context) {
    private val launcher = context.asLauncher()
    private var shown: RemoteViews? = null

    init {
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }

    fun show(views: RemoteViews?) {
        if (views == null || views === shown) return
        shown = views
        removeAllViews()
        addView(views.apply(launcher, this))
    }

    // The preview is only for looking at, so taps must not open the clock app.
    override fun onInterceptTouchEvent(event: MotionEvent) = true
}

/**
 * Launchers draw widgets in a restricted context, where some things that work in the app do not,
 * such as bundled fonts. Drawing the same way here keeps previews and tests honest.
 */
internal fun Context.asLauncher(): Context = createPackageContext(packageName, Context.CONTEXT_RESTRICTED)
