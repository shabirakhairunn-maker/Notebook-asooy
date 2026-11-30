package com.example.notebookasooy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.notebookasooy.ui.theme.CatatanScreen
import com.example.notebookasooy.ui.theme.NotebookAsooyTheme

/**
 * MainActivity adalah titik masuk (entry point) utama aplikasi Android.
 * Memanggil CatatanScreen di dalam NotebookAsooyTheme.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotebookAsooyTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CatatanScreen()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    NotebookAsooyTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            CatatanScreen()
        }
    }
}
