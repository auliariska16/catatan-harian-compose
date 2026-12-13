package com.example.catatanapp.ui

import com.example.catatanapp.data.KategoriTugas
import com.example.catatanapp.data.Tugas

/**
 * State UI untuk layar Manajemen Tugas Kuliah.
 */
data class TugasUiState(
    val daftarTugas: List<Tugas> = emptyList(),
    val daftarKategori: List<KategoriTugas> = emptyList(),
    val judulInput: String = "",
    val deskripsiInput: String = "",
    val tenggatInput: String = "",
    val statusInput: Boolean = false, // false = Masih Dalam Proses, true = Telah Terselesaikan
    val kategoriIdInput: Long = 1,
    val pencarianQuery: String = "",
    val filterStatus: StatusFilter = StatusFilter.SEMUA,
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val tugasYangDiedit: Tugas? = null
) {
    val sedangMengedit: Boolean get() = tugasYangDiedit != null

    val daftarTugasDifilter: List<Tugas>
        get() {
            val hasilFilterStatus = when (filterStatus) {
                StatusFilter.SEMUA -> daftarTugas
                StatusFilter.DALAM_PROSES -> daftarTugas.filter { !it.statusSelesai }
                StatusFilter.SELESAI -> daftarTugas.filter { it.statusSelesai }
            }
            return if (pencarianQuery.isBlank()) {
                hasilFilterStatus
            } else {
                hasilFilterStatus.filter {
                    it.judul.contains(pencarianQuery, ignoreCase = true) ||
                            it.deskripsi.contains(pencarianQuery, ignoreCase = true) ||
                            it.tenggatWaktu.contains(pencarianQuery, ignoreCase = true)
                }
            }
        }
}

enum class StatusFilter {
    SEMUA, DALAM_PROSES, SELESAI
}
