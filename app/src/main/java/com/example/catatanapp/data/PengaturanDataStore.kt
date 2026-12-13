package com.example.catatanapp.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pengaturanDataStore by preferencesDataStore(name = "pengaturan_catatan_harian")

private object KunciPengaturan {
    val NAMA_PENGGUNA = stringPreferencesKey("nama_pengguna")
    val TAMPILKAN_ISI = booleanPreferencesKey("tampilkan_isi")
}

/**
 * PengaturanDataStore mengelola preferensi pengguna menggunakan Jetpack DataStore Preferences.
 * Menyimpan nama pengguna dan preferensi tampilan isi catatan.
 */
class PengaturanDataStore(private val context: Context) {
    val namaPengguna: Flow<String> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.NAMA_PENGGUNA] ?: ""
    }

    val tampilkanIsi: Flow<Boolean> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.TAMPILKAN_ISI] ?: true
    }

    suspend fun simpanNama(nama: String) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.NAMA_PENGGUNA] = nama.trim()
        }
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.TAMPILKAN_ISI] = tampilkan
        }
    }
}
