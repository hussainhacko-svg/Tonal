package io.github.hussainhacko_svg.tonal.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val PANEL = "panel"

private val PREVIEW_SIZE = DpSize(260.dp, 130.dp)

/** Edits the style that new widgets start with, shown on a digital clock. */
class DefaultStyleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val saved = DigitalClockOptions(DefaultStyle.flow(this@DefaultStyleActivity).first())
            setContent {
                TonalTheme {
                    WidgetConfigScreen(
                        title = R.string.my_style,
                        initial = saved,
                        readOptions = DigitalClockOptions::from,
                        previewSize = PREVIEW_SIZE,
                        widget = DigitalClock(),
                        onCancel = ::finish,
                        onSave = ::save,
                        isDefaultStyle = true,
                        firstPanel = Panel.STYLE.find { it.name == intent.getStringExtra(PANEL) } ?: Panel.Color,
                    )
                }
            }
        }
    }

    private fun save(options: DigitalClockOptions) {
        lifecycleScope.launch {
            DefaultStyle.save(this@DefaultStyleActivity, options.style)
            finish()
        }
    }

    companion object {
        fun intent(context: Context, panel: Panel): Intent = Intent(context, DefaultStyleActivity::class.java).putExtra(PANEL, panel.name)
    }
}
