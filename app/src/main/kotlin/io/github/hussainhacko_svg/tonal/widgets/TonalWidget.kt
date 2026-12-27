package io.github.hussainhacko_svg.tonal.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.composeForPreview
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** What all widgets have in common: options that are stored for each one, and a drawing that depends on the size. */
abstract class TonalWidget : GlanceAppWidget() {
    final override val sizeMode = SizeMode.Exact

    /**
     * Loads what the widget shows besides its options, and returns how to draw it. [appWidgetId] is
     * null for a picture in the app. A picture is drawn once, so it must not wait for changes:
     * collecting a flow in it would never end.
     */
    protected abstract suspend fun content(context: Context, appWidgetId: Int?): @Composable (Preferences) -> Unit

    /** A picture has fixed options, so widgets can load only the data those options need. */
    protected open suspend fun pictureContent(context: Context, state: Preferences): @Composable (Preferences) -> Unit =
        content(context, null)

    final override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = loadWidgetState(context, id)
        val content = content(context, GlanceAppWidgetManager(context).getAppWidgetId(id).takeIf { it > 0 })
        provideContent {
            content(currentState<Preferences>().takeIf { it.asMap().isNotEmpty() } ?: initial)
        }
    }

    /**
     * Draws the widget for the app itself. Much faster than Glance's usual way, which allows five
     * drawings a second to spare the launcher. Glance expects one thread per drawing: with more, it
     * can read a drawing that is still changing, and crash.
     */
    suspend fun picture(context: Context, state: Preferences, size: DpSize): RemoteViews = withContext(Dispatchers.Default.limitedParallelism(1)) {
        val content = pictureContent(context, state)
        Picture(size) { content(state) }.composeForPreview(context, AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN)
    }

    /**
     * Runs until cancelled, so that [update] shows a change at once. Without this, Android first has
     * to start background work, which it may put off once the app closes. Glance ends that work
     * after 45 seconds, unless there is something to do in the last five.
     */
    suspend fun keepReady(context: Context, id: GlanceId) {
        while (true) {
            update(context, id)
            delay(4.seconds)
        }
    }
}

private class Picture(size: DpSize, private val content: @Composable () -> Unit) : GlanceAppWidget() {
    override val previewSizeMode = SizeMode.Responsive(setOf(size))

    override suspend fun provideGlance(context: Context, id: GlanceId) = error("Only for pictures")

    override suspend fun providePreview(context: Context, widgetCategory: Int) = provideContent(content)
}
