package com.example.catatanapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) untuk tabel `tugas` dan `kategori_tugas`.
 */
@Dao
interface TugasDao {
    @Query("SELECT * FROM tugas ORDER BY dibuat_pada DESC")
    fun amatiSemuaTugas(): Flow<List<Tugas>>

    @Query("SELECT * FROM kategori_tugas")
    fun amatiSemuaKategori(): Flow<List<KategoriTugas>>

    @Insert
    suspend fun sisipkanKategori(kategori: KategoriTugas): Long

    @Insert
    suspend fun sisipkanTugas(tugas: Tugas): Long

    @Update
    suspend fun perbaruiTugas(tugas: Tugas)

    @Delete
    suspend fun hapusTugas(tugas: Tugas)

    @Query("DELETE FROM tugas WHERE id = :id")
    suspend fun hapusTugasById(id: Long)
}
