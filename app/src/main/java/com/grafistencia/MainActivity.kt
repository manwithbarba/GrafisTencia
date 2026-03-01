package com.grafistencia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.grafistencia.ui.screen.GraphScreen
import com.grafistencia.ui.theme.GrafisTenciaTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry point of GrafisTencia.
 * Sets up edge-to-edge display and the Compose UI tree.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrafisTenciaTheme {
                GraphScreen()
            }
        }
    }
}
