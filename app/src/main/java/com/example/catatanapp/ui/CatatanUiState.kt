package com.example.catatanapp.ui

import com.example.catatanapp.data.Catatan

/**
 * State UI yang merepresentasikan seluruh keadaan layar catatan harian (Single Source of Truth).
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val isiInput: String = "",
    val tanggalInput: String = "",
    val moodInput: String = "",
    val pencarianQuery: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val catatanYangDiedit: Catatan? = null,
    val namaInput: String = "",
    val namaTersimpan: String = "",
    val tampilkanIsi: Boolean = true
) {
    val sedangMengedit: Boolean get() = catatanYangDiedit != null

    val daftarDifilter: List<Catatan>
        get() = if (pencarianQuery.isBlank()) {
            daftar
        } else {
            daftar.filter {
                it.judul.contains(pencarianQuery, ignoreCase = true) ||
                        it.isi.contains(pencarianQuery, ignoreCase = true) ||
                        it.mood.contains(pencarianQuery, ignoreCase = true) ||
                        it.tanggal.contains(pencarianQuery, ignoreCase = true)
            }
        }
}
