package com.example.catatanapp.data

import kotlinx.coroutines.flow.Flow

/**
 * TugasRepository bertindak sebagai Single Source of Truth untuk operasi data tugas dan kategori.
 */
class TugasRepository(private val tugasDao: TugasDao) {
    val daftarTugas: Flow<List<Tugas>> = tugasDao.amatiSemuaTugas()
    val daftarKategori: Flow<List<KategoriTugas>> = tugasDao.amatiSemuaKategori()

    suspend fun tambahTugas(
        judul: String,
        deskripsi: String,
        tenggatWaktu: String,
        statusSelesai: Boolean,
        kategoriId: Long
    ) {
        tugasDao.sisipkanTugas(
            Tugas(
                judul = judul,
                deskripsi = deskripsi,
                tenggatWaktu = tenggatWaktu,
                statusSelesai = statusSelesai,
                kategoriId = kategoriId
            )
        )
    }

    suspend fun ubahTugas(tugas: Tugas) {
        tugasDao.perbaruiTugas(tugas)
    }

    suspend fun hapusTugas(id: Long) {
        tugasDao.hapusTugasById(id)
    }

    suspend fun tambahKategori(nama: String) {
        tugasDao.sisipkanKategori(KategoriTugas(namaKategori = nama))
    }
}
