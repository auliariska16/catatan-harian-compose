package com.example.catatanapp.ui

import com.example.catatanapp.data.Catatan

/**
 * Sealed interface untuk seluruh event (intent) yang dikirimkan oleh UI ke ViewModel.
 */
sealed interface CatatanEvent {
    data class JudulBerubah(val nilai: String) : CatatanEvent
    data class IsiBerubah(val nilai: String) : CatatanEvent
    data class TanggalBerubah(val nilai: String) : CatatanEvent
    data class MoodBerubah(val nilai: String) : CatatanEvent
    data class PencarianBerubah(val nilai: String) : CatatanEvent
    data object Simpan : CatatanEvent
    data class Hapus(val id: Long) : CatatanEvent
    data class MulaiUbah(val catatan: Catatan) : CatatanEvent
    data object BatalUbah : CatatanEvent
    data class NamaBerubah(val nilai: String) : CatatanEvent
    data object SimpanNama : CatatanEvent
    data class TampilkanIsiBerubah(val nilai: Boolean) : CatatanEvent
}
