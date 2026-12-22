package io.github.hussainhacko_svg.tonal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.hussainhacko_svg.tonal.ui.GalleryScreen
import io.github.hussainhacko_svg.tonal.ui.TonalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TonalTheme {
                GalleryScreen()
            }
        }
    }
}
