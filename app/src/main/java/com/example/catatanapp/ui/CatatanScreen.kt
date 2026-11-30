package com.example.catatanapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatanapp.data.Catatan
import com.example.catatanapp.ui.theme.CatatanHarianTheme

@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CatatanContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Catatan Harian",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "Tuliskan momen, perasaan, dan kegiatan harian Anda di sini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = state.judulInput,
                onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
                label = { Text("Judul Catatan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.tanggalInput,
                onValueChange = { onEvent(CatatanEvent.TanggalBerubah(it)) },
                label = { Text("Tanggal (Cth: 20 Mei 2025)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.moodInput,
                onValueChange = { onEvent(CatatanEvent.MoodBerubah(it)) },
                label = { Text("Mood / Kategori (Cth: Bahagia / Pribadi)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.isiInput,
                onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
                label = { Text("Isi Catatan") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = { onEvent(CatatanEvent.Simpan) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Catatan Harian")
            }

            state.pesan?.let { pesan ->
                val gagal = pesan.contains("kosong", ignoreCase = true)
                Text(
                    text = pesan,
                    color = if (gagal) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    fontWeight = FontWeight.Medium
                )
            }

            DaftarCatatan(state = state, onEvent = onEvent)
        }
    }
}

@Composable
private fun DaftarCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator(
            modifier = Modifier.padding(vertical = 16.dp)
        )

        state.daftar.isEmpty() -> Text(
            "Belum ada catatan harian.",
            modifier = Modifier.padding(vertical = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Daftar Catatan Harian",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
            state.daftar.forEach { catatan ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                catatan.judul,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (catatan.tanggal.isNotBlank()) {
                                    Text(
                                        "📅 ${catatan.tanggal}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (catatan.mood.isNotBlank()) {
                                    Text(
                                        "✨ ${catatan.mood}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            if (catatan.isi.isNotBlank()) {
                                Text(
                                    catatan.isi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(onClick = { onEvent(CatatanEvent.Hapus(catatan.id)) }) {
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Normal State Preview")
@Composable
private fun CatatanContentPreview() {
    CatatanHarianTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                daftar = listOf(
                    Catatan(
                        id = 1,
                        judul = "Hari yang Menyenangkan",
                        isi = "Pergi berjalan-jalan ke taman bunga bersama keluarga.",
                        tanggal = "20 Mei 2025",
                        mood = "Bahagia 🌸"
                    ),
                    Catatan(
                        id = 2,
                        judul = "Refleksi Diri",
                        isi = "Belajar hal baru tentang pengembangan diri dan produktivitas.",
                        tanggal = "21 Mei 2025",
                        mood = "Termotivasi 💡"
                    )
                )
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Loading State Preview")
@Composable
private fun CatatanLoadingPreview() {
    CatatanHarianTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = true,
                daftar = emptyList()
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Error State Preview")
@Composable
private fun CatatanErrorPreview() {
    CatatanHarianTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                daftar = emptyList(),
                pesan = "Judul tidak boleh kosong"
            ),
            onEvent = {}
        )
    }
}
