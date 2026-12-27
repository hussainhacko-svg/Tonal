package io.github.hussainhacko_svg.tonal.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.Styles
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClock
import io.github.hussainhacko_svg.tonal.widgets.clock.DigitalClockOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val PANEL = "panel"
private const val STYLE_ID = "style_id"

private val PREVIEW_SIZE = DpSize(260.dp, 130.dp)

/** Edits either a named snapshot or the default, shown on a digital clock. */
class DefaultStyleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val id = intent.getStringExtra(STYLE_ID)
            val entry = id?.let { Styles.flow(this@DefaultStyleActivity).first().entries.find { it.id == id } }
            if (id != null && entry == null) {
                finish()
                return@launch
            }
            val saved = DigitalClockOptions(entry?.style ?: DefaultStyle.flow(this@DefaultStyleActivity).first())
            setContent {
                TonalTheme {
                    WidgetConfigScreen(
                        title = if (entry == null) R.string.my_style else R.string.edit_style,
                        initial = saved,
                        readOptions = DigitalClockOptions::from,
                        previewSize = PREVIEW_SIZE,
                        widget = DigitalClock(),
                        onCancel = ::finish,
                        onSave = { options ->
                            lifecycleScope.writeStyle(this@DefaultStyleActivity) {
                                if (entry == null) {
                                    DefaultStyle.save(this@DefaultStyleActivity, options.style)
                                } else if (!Styles.update(this@DefaultStyleActivity, entry.id, options.style)) {
                                    Toast.makeText(this@DefaultStyleActivity, R.string.style_missing, Toast.LENGTH_SHORT).show()
                                    return@writeStyle
                                }
                                finish()
                            }
                        },
                        isDefaultStyle = true,
                        firstPanel = Panel.STYLE.find { it.name == intent.getStringExtra(PANEL) } ?: Panel.Color,
                    )
                }
            }
        }
    }

    companion object {
        fun edit(context: Context, id: String): Intent = Intent(context, DefaultStyleActivity::class.java).putExtra(STYLE_ID, id)

        fun intent(context: Context, panel: Panel): Intent = Intent(context, DefaultStyleActivity::class.java).putExtra(PANEL, panel.name)
    }
}
