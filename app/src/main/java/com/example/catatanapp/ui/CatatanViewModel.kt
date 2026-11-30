package com.example.catatanapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatanapp.data.CatatanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * CatatanViewModel bertindak sebagai pengelola logika bisnis dan state layar catatan harian.
 * Bertahan saat terjadi perubahan konfigurasi (seperti rotasi layar) dan otomatis dibersihkan saat layar ditutup.
 * Menggunakan [CatatanRepository] sebagai sumber data.
 */
class CatatanViewModel : ViewModel() {
    // Instance repository untuk mengakses data catatan harian
    private val repository = CatatanRepository()

    // MutableStateFlow internal untuk memutakhirkan state UI secara reaktif
    private val _uiState = MutableStateFlow(CatatanUiState())

    // StateFlow publik read-only yang diobservasi oleh Composable UI
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    init {
        // Blok init berjalan saat ViewModel pertama kali dibuat.
        // Memuat data awal dan mendengarkan perubahan pada Flow repository.
        viewModelScope.launch {
            repository.muatAwal()
            repository.catatan.collect { daftar ->
                _uiState.update {
                    it.copy(daftar = daftar, sedangMemuat = false)
                }
            }
        }
    }

    /**
     * Fungsi utama penerima event (intent) dari UI.
     * Mengarahkan setiap [CatatanEvent] ke fungsi penanganan yang sesuai.
     */
    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.JudulBerubah ->
                _uiState.update { it.copy(judulInput = event.nilai, pesan = null) }
            is CatatanEvent.IsiBerubah ->
                _uiState.update { it.copy(isiInput = event.nilai, pesan = null) }
            is CatatanEvent.TanggalBerubah ->
                _uiState.update { it.copy(tanggalInput = event.nilai, pesan = null) }
            is CatatanEvent.MoodBerubah ->
                _uiState.update { it.copy(moodInput = event.nilai, pesan = null) }
            CatatanEvent.Simpan -> simpan()
            is CatatanEvent.Hapus -> hapus(event.id)
        }
    }

    /**
     * Memvalidasi input dan menyimpan catatan harian baru ke dalam repository.
     */
    private fun simpan() {
        val sekarang = _uiState.value
        // Validasi: Judul tidak boleh kosong
        if (sekarang.judulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Judul tidak boleh kosong") }
            return
        }
        val judul = sekarang.judulInput.trim()
        val isi = sekarang.isiInput.trim()
        val tanggal = sekarang.tanggalInput.trim().ifBlank { "Hari Ini" }
        val mood = sekarang.moodInput.trim().ifBlank { "Umum" }

        viewModelScope.launch {
            repository.tambah(judul, isi, tanggal, mood)
            // Reset input field setelah berhasil menyimpan dan tampilkan pesan sukses
            _uiState.update {
                it.copy(
                    judulInput = "",
                    isiInput = "",
                    tanggalInput = "",
                    moodInput = "",
                    pesan = "Catatan harian tersimpan"
                )
            }
        }
    }

    /**
     * Menghapus catatan dari repository berdasarkan ID.
     */
    private fun hapus(id: Int) {
        viewModelScope.launch {
            repository.hapus(id)
        }
    }
}
