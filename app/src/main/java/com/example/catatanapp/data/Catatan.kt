package com.example.catatanapp.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas Room yang merepresentasikan tabel `catatan` di database SQLite.
 * Menyimpan informasi id, judul, isi, tanggal, mood, dan timestamp pembuatan.
 */
@Entity(tableName = "catatan")
data class Catatan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val judul: String,
    val isi: String,
    val tanggal: String = "",
    val mood: String = "Umum",
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long = System.currentTimeMillis()
)
