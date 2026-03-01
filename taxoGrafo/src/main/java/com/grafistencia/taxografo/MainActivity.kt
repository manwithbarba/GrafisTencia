package com.grafistencia.taxografo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.grafistencia.taxografo.data.repository.TaxonRepository
import com.grafistencia.taxografo.ui.screen.TaxoTreeScreen
import com.grafistencia.taxografo.ui.screen.TaxoTreeViewModel

class MainActivity : ComponentActivity() {

    // Instanciación manual simple sin inyectores pesados para prototipo rápido
    @Suppress("UNCHECKED_CAST")
    private val viewModel: TaxoTreeViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = TaxonRepository(applicationContext)
                return TaxoTreeViewModel(repository) as T
            }
        }
    }

    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        setContent {
            // Theme minimalista para el prototipo
            TaxoTreeScreen(viewModel = viewModel)
        }
    }
}
