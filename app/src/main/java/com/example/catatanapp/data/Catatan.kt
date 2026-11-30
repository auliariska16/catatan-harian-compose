package com.example.catatanapp.data

/**
 * Data class yang merepresentasikan entitas sebuah Catatan Harian.
 *
 * @property id Nomor identifikasi unik untuk setiap catatan.
 * @property judul Judul atau topik dari catatan harian.
 * @property isi Rincian atau isi lengkap dari catatan harian.
 * @property tanggal Tanggal pembuatan/kejadian catatan harian.
 * @property mood Kategori mood atau suasana hati catatan harian.
 */
data class Catatan(
    val id: Int,
    val judul: String,
    val isi: String,
    val tanggal: String,
    val mood: String
)
