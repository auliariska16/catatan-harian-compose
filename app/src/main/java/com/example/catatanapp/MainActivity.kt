package com.example.catatanapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.catatanapp.ui.CatatanScreen
import com.example.catatanapp.ui.theme.CatatanHarianTheme

/**
 * MainActivity adalah titik masuk (entry point) utama aplikasi Android Catatan Harian.
 * Kelas ini mewarisi ComponentActivity dan menggunakan Jetpack Compose untuk merender antarmuka pengguna (UI).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CatatanHarianTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CatatanScreen()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainActivityPreview() {
    CatatanHarianTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            CatatanScreen()
        }
    }
}
