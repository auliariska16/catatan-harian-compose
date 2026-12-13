package com.example.catatanapp.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabel 2: Entitas Room untuk Data Tugas Kuliah.
 * Memiliki 4 kolom utama:
 * 1. judul (Judul Tugas)
 * 2. deskripsi (Isi / Keterangan Tugas)
 * 3. tenggatWaktu (Deadline / Tanggal Pengumpulan)
 * 4. statusSelesai (Status: true = Telah Terselesaikan, false = Masih Dalam Proses)
 */
@Entity(tableName = "tugas")
data class Tugas(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val judul: String,
    val deskripsi: String,
    @ColumnInfo(name = "tenggat_waktu")
    val tenggatWaktu: String,
    @ColumnInfo(name = "status_selesai")
    val statusSelesai: Boolean = false, // false = Masih Dalam Proses, true = Telah Terselesaikan
    @ColumnInfo(name = "kategori_id")
    val kategoriId: Long = 1,
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long = System.currentTimeMillis()
)
