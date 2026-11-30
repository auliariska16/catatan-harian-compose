package com.example.catatanapp.ui

import com.example.catatanapp.data.Catatan

/**
 * Data class yang menyimpan seluruh keadaan (State) UI untuk layar catatan harian pada waktu tertentu.
 * Menjadi representasi tunggal (Single Source of Truth) bagi komponen Composable untuk dirender.
 *
 * @property daftar Daftar objek [Catatan] yang saat ini tersimpan.
 * @property judulInput Nilai teks saat ini pada input field Judul.
 * @property isiInput Nilai teks saat ini pada input field Isi catatan.
 * @property tanggalInput Nilai teks saat ini pada input field Tanggal.
 * @property moodInput Nilai teks saat ini pada input field Mood / Kategori.
 * @property sedangMemuat Status apakah aplikasi sedang dalam proses memuat data awal.
 * @property pesan Pesan status atau umpan balik (feedback/error) bagi pengguna.
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val isiInput: String = "",
    val tanggalInput: String = "",
    val moodInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null
)
