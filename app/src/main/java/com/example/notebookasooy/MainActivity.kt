package com.example.notebookasooy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.notebookasooy.ui.theme.NotebookAsooyTheme
import com.example.notebookasooy.ui.tugas.BerandaScreen
import com.example.notebookasooy.ui.tugas.FormScreen
import com.example.notebookasooy.ui.tugas.Layar
import com.example.notebookasooy.ui.tugas.SplashScreen
import com.example.notebookasooy.ui.tugas.TugasEvent
import com.example.notebookasooy.ui.tugas.TugasViewModel

/**
 * MainActivity adalah titik masuk (entry point) utama aplikasi Android.
 * Alur: SplashScreen -> Beranda <-> Form tambah/edit tugas.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: TugasViewModel by viewModels {
        TugasViewModel.Factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotebookAsooyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AplikasiTugas(viewModel)
                }
            }
        }
    }
}

@Composable
fun AplikasiTugas(viewModel: TugasViewModel) {
    val state by viewModel.uiState.collectAsState()
    val onEvent: (TugasEvent) -> Unit = viewModel::onEvent

    // Tombol Back di layar form kembali ke beranda (bukan keluar dari aplikasi)
    BackHandler(enabled = state.layar == Layar.FORM) { onEvent(TugasEvent.Kembali) }

    Crossfade(targetState = state.layar, label = "layar") { layar ->
        when (layar) {
            Layar.SPLASH -> SplashScreen(onSelesai = { onEvent(TugasEvent.SplashSelesai) })
            Layar.BERANDA -> BerandaScreen(state, onEvent)
            Layar.FORM -> FormScreen(state, onEvent)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    NotebookAsooyTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            SplashScreen(onSelesai = {})
        }
    }
}
