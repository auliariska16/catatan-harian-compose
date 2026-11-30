package com.example.catatanapp.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * CatatanRepository bertindak sebagai sumber data tunggal (Single Source of Truth) untuk fitur catatan harian.
 * Mengelola penyimpanan dalam memori (in-memory data source) serta menyediakan StateFlow untuk reaktivitas data.
 */
class CatatanRepository {
    // Penyimpanan internal daftar catatan dalam bentuk MutableList
    private val data = mutableListOf<Catatan>()

    // Penghitung ID otomatis untuk setiap catatan baru
    private var idBerikutnya = 1

    // StateFlow internal untuk menampung perubahan data daftar catatan
    private val _catatan = MutableStateFlow<List<Catatan>>(emptyList())

    // StateFlow publik yang dapat diobservasi oleh ViewModel
    val catatan: StateFlow<List<Catatan>> = _catatan.asStateFlow()

    /**
     * Mensimulasikan pemuatan data awal dari database atau server dengan penundaan (delay).
     */
    suspend fun muatAwal() {
        delay(600) // Simulasi jeda jaringan/disk I/O
        _catatan.value = data.toList()
    }

    /**
     * Menambahkan catatan harian baru ke dalam repositori.
     *
     * @param judul Judul catatan yang akan ditambahkan.
     * @param isi Isi catatan yang akan ditambahkan.
     * @param tanggal Tanggal catatan.
     * @param mood Mood atau kategori catatan.
     */
    suspend fun tambah(judul: String, isi: String, tanggal: String, mood: String) {
        delay(300) // Simulasi jeda proses penyimpanan
        data.add(Catatan(id = idBerikutnya++, judul = judul, isi = isi, tanggal = tanggal, mood = mood))
        _catatan.value = data.toList()
    }

    /**
     * Menghapus catatan berdasarkan ID tertentu.
     *
     * @param id ID catatan yang ingin dihapus.
     */
    suspend fun hapus(id: Int) {
        delay(200) // Simulasi jeda proses penghapusan
        data.removeAll { it.id == id }
        _catatan.value = data.toList()
    }
}
