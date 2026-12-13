package com.example.catatanapp.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatanapp.data.Catatan
import com.example.catatanapp.ui.theme.CatatanHarianTheme

/**
 * Komposable utama untuk layar Catatan Harian.
 * Mengambil state dari [CatatanViewModel] dan merender antarmuka pengguna Material 3.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.pesan) {
        state.pesan?.let { pesan ->
            snackbarHostState.showSnackbar(pesan)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catatan Harian", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        CatatanContent(
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var catatanAkanDihapus by remember { mutableStateOf<Catatan?>(null) }

    if (catatanAkanDihapus != null) {
        AlertDialog(
            onDismissRequest = { catatanAkanDihapus = null },
            title = { Text("Hapus Catatan") },
            text = { Text("Apakah Anda yakin ingin menghapus catatan \"${catatanAkanDihapus?.judul}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        catatanAkanDihapus?.let { onEvent(CatatanEvent.Hapus(it.id)) }
                        catatanAkanDihapus = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { catatanAkanDihapus = null }) {
                    Text("Batal")
                }
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (state.sedangMemuat) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section: Pengaturan Penulis & Prefs
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Halo, ${state.namaTersimpan.ifBlank { "Pengguna" }}! 👋",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = state.namaInput,
                                onValueChange = { onEvent(CatatanEvent.NamaBerubah(it)) },
                                label = { Text("Nama Penulis") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Button(
                                onClick = { onEvent(CatatanEvent.SimpanNama) },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Simpan Nama")
                            }
                        }
                    }
                }

                // Section: Form Tambah / Ubah Catatan
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                if (state.sedangMengedit) "Edit Catatan Harian" else "Tulis Catatan Baru",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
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
                                label = { Text("Mood / Kategori (Cth: Bahagia)") },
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

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                            ) {
                                if (state.sedangMengedit) {
                                    OutlinedButton(onClick = { onEvent(CatatanEvent.BatalUbah) }) {
                                        Text("Batal")
                                    }
                                }
                                Button(onClick = { onEvent(CatatanEvent.Simpan) }) {
                                    Text(if (state.sedangMengedit) "Perbarui" else "Simpan Catatan")
                                }
                            }
                        }
                    }
                }

                // Section: Pencarian & Toggle Tampilan Isi
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.pencarianQuery,
                            onValueChange = { onEvent(CatatanEvent.PencarianBerubah(it)) },
                            label = { Text("Cari Catatan...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (state.pencarianQuery.isNotEmpty()) {
                                    IconButton(onClick = { onEvent(CatatanEvent.PencarianBerubah("")) }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Reset")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 4.dp)
                        ) {
                            Checkbox(
                                checked = state.tampilkanIsi,
                                onCheckedChange = { onEvent(CatatanEvent.TampilkanIsiBerubah(it)) }
                            )
                            Text("Tampilkan isi catatan di daftar", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // Section: Daftar Catatan
                item {
                    Text(
                        "Daftar Catatan (${state.daftarDifilter.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (state.daftarDifilter.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Belum ada catatan harian.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.daftarDifilter, key = { it.id }) { catatan ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        catatan.judul,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row {
                                        IconButton(onClick = { onEvent(CatatanEvent.MulaiUbah(catatan)) }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.secondary)
                                        }
                                        IconButton(onClick = { catatanAkanDihapus = catatan }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "📅 ${catatan.tanggal.ifBlank { "Tanpa Tanggal" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        "✨ ${catatan.mood}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (state.tampilkanIsi) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        catatan.isi,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
