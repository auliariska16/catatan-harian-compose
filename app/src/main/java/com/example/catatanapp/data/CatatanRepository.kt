package com.example.catatanapp.data

import kotlinx.coroutines.flow.Flow

/**
 * CatatanRepository bertindak sebagai Single Source of Truth bagi ViewModel,
 * menghubungkan Room DAO dan DataStore Preferences.
 */
class CatatanRepository(
    private val dao: CatatanDao,
    private val pengaturan: PengaturanDataStore
) {
    val catatan: Flow<List<Catatan>> = dao.amatiSemua()
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val tampilkanIsi: Flow<Boolean> = pengaturan.tampilkanIsi

    suspend fun tambah(judul: String, isi: String, tanggal: String, mood: String) {
        dao.sisipkan(Catatan(judul = judul, isi = isi, tanggal = tanggal, mood = mood))
    }

    suspend fun ubah(catatan: Catatan) {
        dao.perbarui(catatan)
    }

    suspend fun hapus(id: Long) {
        dao.hapusById(id)
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        pengaturan.simpanTampilkanIsi(tampilkan)
    }
}
