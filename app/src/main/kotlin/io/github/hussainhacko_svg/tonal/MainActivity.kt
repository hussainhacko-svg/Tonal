package io.github.hussainhacko_svg.tonal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import io.github.hussainhacko_svg.tonal.ui.TonalApp
import io.github.hussainhacko_svg.tonal.ui.TonalTheme
import io.github.hussainhacko_svg.tonal.widgets.redrawWidgets
import io.github.hussainhacko_svg.tonal.widgets.weather.followLocation
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            // Lets the screen draw first. A restart can mean a new language, which widgets need at once.
            if (savedInstanceState == null) delay(2.seconds)
            redrawWidgets(this@MainActivity)
            if (savedInstanceState == null) followLocation(this@MainActivity, lifecycle)
        }
        setContent {
            TonalTheme {
                TonalApp()
            }
        }
    }
}
