package com.grafistencia.taxografo.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.grafistencia.taxografo.ui.tree.CollapsibleTreeCanvas

@Composable
fun TaxoTreeScreen(viewModel: TaxoTreeViewModel) {
    val rootNode by viewModel.rootNode.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E)) // Fondo oscuro
    ) {
        if (rootNode == null) {
            Text(
                text = "Cargando Árbol Taxonómico...",
                color = Color.White,
                modifier = Alignment.Center.align(Alignment.Center)
            )
        } else {
            CollapsibleTreeCanvas(
                rootNode = rootNode,
                onNodeTapped = { clickedNode ->
                    viewModel.onNodeTapped(clickedNode)
                }
            )
        }
    }
}
