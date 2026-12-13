package com.example.catatanapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatanapp.data.Catatan
import com.example.catatanapp.data.CatatanDatabase
import com.example.catatanapp.data.CatatanRepository
import com.example.catatanapp.data.PengaturanDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * CatatanViewModel mengelola state layar dan logika bisnis menggunakan AndroidViewModel.
 * Berinteraksi dengan [CatatanRepository] untuk persistensi data Room dan DataStore.
 */
class CatatanViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CatatanRepository(
        dao = CatatanDatabase.getInstance(application).catatanDao(),
        pengaturan = PengaturanDataStore(application)
    )

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    private var namaInputSudahDisiapkan = false

    init {
        viewModelScope.launch {
            try {
                combine(
                    repository.catatan,
                    repository.namaPengguna,
                    repository.tampilkanIsi
                ) { daftar, nama, tampilkan ->
                    Triple(daftar, nama, tampilkan)
                }.collect { (daftar, nama, tampilkan) ->
                    _uiState.update { state ->
                        val namaInput = if (namaInputSudahDisiapkan) state.namaInput else nama
                        namaInputSudahDisiapkan = true
                        state.copy(
                            daftar = daftar,
                            namaTersimpan = nama,
                            namaInput = namaInput,
                            tampilkanIsi = tampilkan,
                            sedangMemuat = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(pesan = "Gagal memuat data: ${e.localizedMessage}", sedangMemuat = false) }
            }
        }
    }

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
            is CatatanEvent.PencarianBerubah ->
                _uiState.update { it.copy(pencarianQuery = event.nilai) }
            CatatanEvent.Simpan -> simpan()
            is CatatanEvent.Hapus -> hapus(event.id)
            is CatatanEvent.MulaiUbah -> {
                _uiState.update {
                    it.copy(
                        catatanYangDiedit = event.catatan,
                        judulInput = event.catatan.judul,
                        isiInput = event.catatan.isi,
                        tanggalInput = event.catatan.tanggal,
                        moodInput = event.catatan.mood,
                        pesan = null
                    )
                }
            }
            CatatanEvent.BatalUbah -> bersihkanForm()
            is CatatanEvent.NamaBerubah ->
                _uiState.update { it.copy(namaInput = event.nilai) }
            CatatanEvent.SimpanNama -> simpanNama()
            is CatatanEvent.TampilkanIsiBerubah -> ubahTampilanIsi(event.nilai)
        }
    }

    private fun simpan() {
        val sekarang = _uiState.value
        if (sekarang.judulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Judul catatan tidak boleh kosong") }
            return
        }
        val judul = sekarang.judulInput.trim()
        val isi = sekarang.isiInput.trim()
        val tanggal = sekarang.tanggalInput.trim().ifBlank { "Hari Ini" }
        val mood = sekarang.moodInput.trim().ifBlank { "Umum" }
        val yangDiedit = sekarang.catatanYangDiedit

        viewModelScope.launch {
            try {
                if (yangDiedit == null) {
                    repository.tambah(judul, isi, tanggal, mood)
                    _uiState.update {
                        it.copy(
                            judulInput = "",
                            isiInput = "",
                            tanggalInput = "",
                            moodInput = "",
                            pesan = "Catatan berhasil disimpan"
                        )
                    }
                } else {
                    repository.ubah(
                        yangDiedit.copy(
                            judul = judul,
                            isi = isi,
                            tanggal = tanggal,
                            mood = mood
                        )
                    )
                    _uiState.update {
                        it.copy(
                            judulInput = "",
                            isiInput = "",
                            tanggalInput = "",
                            moodInput = "",
                            catatanYangDiedit = null,
                            pesan = "Catatan berhasil diperbarui"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(pesan = "Gagal menyimpan: ${e.localizedMessage}") }
            }
        }
    }

    private fun hapus(id: Long) {
        viewModelScope.launch {
            try {
                repository.hapus(id)
                _uiState.update { state ->
                    val sedangMengeditIni = state.catatanYangDiedit?.id == id
                    if (sedangMengeditIni) {
                        state.copy(
                            catatanYangDiedit = null,
                            judulInput = "",
                            isiInput = "",
                            tanggalInput = "",
                            moodInput = "",
                            pesan = "Catatan dihapus"
                        )
                    } else {
                        state.copy(pesan = "Catatan dihapus")
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(pesan = "Gagal menghapus: ${e.localizedMessage}") }
            }
        }
    }

    private fun simpanNama() {
        val nama = _uiState.value.namaInput
        viewModelScope.launch {
            try {
                repository.simpanNama(nama)
                _uiState.update { it.copy(pesan = "Nama penulis diperbarui") }
            } catch (e: Exception) {
                _uiState.update { it.copy(pesan = "Gagal menyimpan nama") }
            }
        }
    }

    private fun ubahTampilanIsi(tampilkan: Boolean) {
        viewModelScope.launch {
            repository.simpanTampilkanIsi(tampilkan)
        }
    }

    private fun bersihkanForm() {
        _uiState.update {
            it.copy(
                judulInput = "",
                isiInput = "",
                tanggalInput = "",
                moodInput = "",
                catatanYangDiedit = null,
                pesan = null
            )
        }
    }
}
