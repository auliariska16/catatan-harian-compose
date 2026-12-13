package com.example.catatanapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Singleton Room Database untuk Catatan Harian & Manajemen Tugas (2 Tabel Utama).
 */
@Database(
    entities = [Catatan::class, KategoriTugas::class, Tugas::class],
    version = 2,
    exportSchema = false
)
abstract class CatatanDatabase : RoomDatabase() {
    abstract fun catatanDao(): CatatanDao
    abstract fun tugasDao(): TugasDao

    companion object {
        @Volatile
        private var INSTANCE: CatatanDatabase? = null

        fun getInstance(context: Context): CatatanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CatatanDatabase::class.java,
                    "catatan_harian.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    database.tugasDao().sisipkanKategori(KategoriTugas(namaKategori = "Pemrograman Mobile"))
                                    database.tugasDao().sisipkanKategori(KategoriTugas(namaKategori = "Basis Data"))
                                    database.tugasDao().sisipkanKategori(KategoriTugas(namaKategori = "Jaringan Komputer"))
                                    database.tugasDao().sisipkanKategori(KategoriTugas(namaKategori = "Umum / Lainnya"))
                                }
                            }
                        }
                    })
                    .build().also { INSTANCE = it }
            }
        }
    }
}
