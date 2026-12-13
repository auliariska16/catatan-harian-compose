package com.example.catatanapp.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabel 1: Entitas Room untuk Kategori Mata Kuliah / Tugas.
 */
@Entity(tableName = "kategori_tugas")
data class KategoriTugas(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "nama_kategori")
    val namaKategori: String
)
