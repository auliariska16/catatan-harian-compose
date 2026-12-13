package com.example.catatanapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatanapp.data.CatatanDatabase
import com.example.catatanapp.data.Tugas
import com.example.catatanapp.data.TugasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel untuk mengelola state dan logika bisnis Manajemen Tugas Kuliah.
 */
class TugasViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TugasRepository(CatatanDatabase.getInstance(application).tugasDao())

    private val _uiState = MutableStateFlow(TugasUiState())
    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    repository.daftarTugas,
                    repository.daftarKategori
                ) { tugas, kategori ->
                    Pair(tugas, kategori)
                }.collect { (tugas, kategori) ->
                    _uiState.update { state ->
                        state.copy(
                            daftarTugas = tugas,
                            daftarKategori = kategori,
                            sedangMemuat = false,
                            kategoriIdInput = if (state.kategoriIdInput == 1L && kategori.isNotEmpty()) kategori.first().id else state.kategoriIdInput
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(pesan = "Gagal memuat tugas: ${e.localizedMessage}", sedangMemuat = false) }
            }
        }
    }

    fun onEvent(event: TugasEvent) {
        when (event) {
            is TugasEvent.JudulBerubah -> _uiState.update { it.copy(judulInput = event.nilai, pesan = null) }
            is TugasEvent.DeskripsiBerubah -> _uiState.update { it.copy(deskripsiInput = event.nilai, pesan = null) }
            is TugasEvent.TenggatBerubah -> _uiState.update { it.copy(tenggatInput = event.nilai, pesan = null) }
            is TugasEvent.StatusBerubah -> _uiState.update { it.copy(statusInput = event.nilai) }
            is TugasEvent.KategoriBerubah -> _uiState.update { it.copy(kategoriIdInput = event.nilai) }
            is TugasEvent.PencarianBerubah -> _uiState.update { it.copy(pencarianQuery = event.nilai) }
            is TugasEvent.FilterStatusBerubah -> _uiState.update { it.copy(filterStatus = event.filter) }
            TugasEvent.Simpan -> simpanTugas()
            is TugasEvent.Hapus -> hapusTugas(event.id)
            is TugasEvent.MulaiUbah -> {
                _uiState.update {
                    it.copy(
                        tugasYangDiedit = event.tugas,
                        judulInput = event.tugas.judul,
                        deskripsiInput = event.tugas.deskripsi,
                        tenggatInput = event.tugas.tenggatWaktu,
                        statusInput = event.tugas.statusSelesai,
                        kategoriIdInput = event.tugas.kategoriId,
                        pesan = null
                    )
                }
            }
            TugasEvent.BatalUbah -> bersihkanForm()
            is TugasEvent.ToggleStatusSelesai -> {
                viewModelScope.launch {
                    repository.ubahTugas(event.tugas.copy(statusSelesai = !event.tugas.statusSelesai))
                }
            }
        }
    }

    private fun simpanTugas() {
        val state = _uiState.value
        if (state.judulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Judul tugas tidak boleh kosong") }
            return
        }
        val judul = state.judulInput.trim()
        val deskripsi = state.deskripsiInput.trim()
        val tenggat = state.tenggatInput.trim().ifBlank { "Hari Ini" }
        val status = state.statusInput
        val kategoriId = state.kategoriIdInput
        val yangDiedit = state.tugasYangDiedit

        viewModelScope.launch {
            try {
                if (yangDiedit == null) {
                    repository.tambahTugas(judul, deskripsi, tenggat, status, kategoriId)
                    _uiState.update {
                        it.copy(
                            judulInput = "",
                            deskripsiInput = "",
                            tenggatInput = "",
                            statusInput = false,
                            pesan = "Tugas berhasil ditambahkan"
                        )
                    }
                } else {
                    repository.ubahTugas(
                        yangDiedit.copy(
                            judul = judul,
                            deskripsi = deskripsi,
                            tenggatWaktu = tenggat,
                            statusSelesai = status,
                            kategoriId = kategoriId
                        )
                    )
                    _uiState.update {
                        it.copy(
                            judulInput = "",
                            deskripsiInput = "",
                            tenggatInput = "",
                            statusInput = false,
                            tugasYangDiedit = null,
                            pesan = "Tugas berhasil diperbarui"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(pesan = "Gagal menyimpan tugas: ${e.localizedMessage}") }
            }
        }
    }

    private fun hapusTugas(id: Long) {
        viewModelScope.launch {
            try {
                repository.hapusTugas(id)
                _uiState.update { it.copy(pesan = "Tugas berhasil dihapus") }
            } catch (e: Exception) {
                _uiState.update { it.copy(pesan = "Gagal menghapus tugas: ${e.localizedMessage}") }
            }
        }
    }

    private fun bersihkanForm() {
        _uiState.update {
            it.copy(
                judulInput = "",
                deskripsiInput = "",
                tenggatInput = "",
                statusInput = false,
                tugasYangDiedit = null,
                pesan = null
            )
        }
    }
}
