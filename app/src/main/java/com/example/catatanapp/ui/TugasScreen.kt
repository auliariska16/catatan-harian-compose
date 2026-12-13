package com.example.catatanapp.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatanapp.data.Tugas

/**
 * Layar utama Manajemen Tugas Kuliah (Tugas Pertemuan 10 Pak Fauzan).
 * Menyediakan form input 4 kolom, pilihan kategori (Tabel Kategori), dan indikator status tugas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TugasScreen(viewModel: TugasViewModel = viewModel()) {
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
                title = { Text("Manajemen Tugas Kuliah", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        TugasContent(
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun TugasContent(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var tugasAkanDihapus by remember { mutableStateOf<Tugas?>(null) }

    if (tugasAkanDihapus != null) {
        AlertDialog(
            onDismissRequest = { tugasAkanDihapus = null },
            title = { Text("Hapus Tugas") },
            text = { Text("Apakah Anda yakin ingin menghapus tugas \"${tugasAkanDihapus?.judul}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        tugasAkanDihapus?.let { onEvent(TugasEvent.Hapus(it.id)) }
                        tugasAkanDihapus = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { tugasAkanDihapus = null }) {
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
                // Section: Form Input Tugas (4 Kolom Utama + Status & Kategori)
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
                                if (state.sedangMengedit) "Edit Tugas Kuliah" else "Tambah Tugas Baru",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            // Kolom 1: Judul Tugas
                            OutlinedTextField(
                                value = state.judulInput,
                                onValueChange = { onEvent(TugasEvent.JudulBerubah(it)) },
                                label = { Text("1. Judul Tugas") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            // Kolom 2: Deskripsi Tugas
                            OutlinedTextField(
                                value = state.deskripsiInput,
                                onValueChange = { onEvent(TugasEvent.DeskripsiBerubah(it)) },
                                label = { Text("2. Deskripsi / Keterangan Tugas") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )

                            // Kolom 3: Tenggat Waktu (Deadline)
                            OutlinedTextField(
                                value = state.tenggatInput,
                                onValueChange = { onEvent(TugasEvent.TenggatBerubah(it)) },
                                label = { Text("3. Tenggat Waktu (Cth: 25 Mei 2025)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            // Pilihan Kategori Mata Kuliah (Relasi Tabel Kategori)
                            Text("Pilih Kategori Mata Kuliah:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.daftarKategori) { kat ->
                                    FilterChip(
                                        selected = state.kategoriIdInput == kat.id,
                                        onClick = { onEvent(TugasEvent.KategoriBerubah(kat.id)) },
                                        label = { Text(kat.namaKategori) }
                                    )
                                }
                            }

                            // Kolom 4: Status Tugas (Telah Terselesaikan / Masih Dalam Proses)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("4. Status Tugas", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        if (state.statusInput) "Status: Telah Terselesaikan" else "Status: Masih Dalam Proses",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (state.statusInput) Color(0xFF2E7D32) else Color(0xFFEF6C00)
                                    )
                                }
                                Switch(
                                    checked = state.statusInput,
                                    onCheckedChange = { onEvent(TugasEvent.StatusBerubah(it)) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                            ) {
                                if (state.sedangMengedit) {
                                    OutlinedButton(onClick = { onEvent(TugasEvent.BatalUbah) }) {
                                        Text("Batal")
                                    }
                                }
                                Button(onClick = { onEvent(TugasEvent.Simpan) }) {
                                    Text(if (state.sedangMengedit) "Perbarui Tugas" else "Simpan Tugas")
                                }
                            }
                        }
                    }
                }

                // Section: Pencarian & Filter Status
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.pencarianQuery,
                            onValueChange = { onEvent(TugasEvent.PencarianBerubah(it)) },
                            label = { Text("Cari Tugas...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (state.pencarianQuery.isNotEmpty()) {
                                    IconButton(onClick = { onEvent(TugasEvent.PencarianBerubah("")) }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Reset")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Filter Status Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.filterStatus == StatusFilter.SEMUA,
                                onClick = { onEvent(TugasEvent.FilterStatusBerubah(StatusFilter.SEMUA)) },
                                label = { Text("Semua") }
                            )
                            FilterChip(
                                selected = state.filterStatus == StatusFilter.DALAM_PROSES,
                                onClick = { onEvent(TugasEvent.FilterStatusBerubah(StatusFilter.DALAM_PROSES)) },
                                label = { Text("Dalam Proses") }
                            )
                            FilterChip(
                                selected = state.filterStatus == StatusFilter.SELESAI,
                                onClick = { onEvent(TugasEvent.FilterStatusBerubah(StatusFilter.SELESAI)) },
                                label = { Text("Selesai") }
                            )
                        }
                    }
                }

                // Section: Daftar Tugas
                item {
                    Text(
                        "Daftar Tugas (${state.daftarTugasDifilter.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (state.daftarTugasDifilter.isEmpty()) {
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
                                    "Tidak ada tugas ditemukan.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.daftarTugasDifilter, key = { it.id }) { tugas ->
                        val namaKategori = state.daftarKategori.find { it.id == tugas.kategoriId }?.namaKategori ?: "Umum"
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            tugas.judul,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "📁 $namaKategori",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onEvent(TugasEvent.MulaiUbah(tugas)) }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.secondary)
                                        }
                                        IconButton(onClick = { tugasAkanDihapus = tugas }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }

                                Text(
                                    tugas.deskripsi,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "⏰ Deadline: ${tugas.tenggatWaktu}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )

                                    // Status Badge & Toggle
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = if (tugas.statusSelesai) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                                    shape = MaterialTheme.shapes.small
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = if (tugas.statusSelesai) "✓ Telah Terselesaikan" else "⏳ Masih Dalam Proses",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (tugas.statusSelesai) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Checkbox(
                                            checked = tugas.statusSelesai,
                                            onCheckedChange = { onEvent(TugasEvent.ToggleStatusSelesai(tugas)) }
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
}
