package com.example.catatanapp.ui

import com.example.catatanapp.data.Tugas

/**
 * Sealed interface untuk event manajemen tugas kuliah.
 */
sealed interface TugasEvent {
    data class JudulBerubah(val nilai: String) : TugasEvent
    data class DeskripsiBerubah(val nilai: String) : TugasEvent
    data class TenggatBerubah(val nilai: String) : TugasEvent
    data class StatusBerubah(val nilai: Boolean) : TugasEvent
    data class KategoriBerubah(val nilai: Long) : TugasEvent
    data class PencarianBerubah(val nilai: String) : TugasEvent
    data class FilterStatusBerubah(val filter: StatusFilter) : TugasEvent
    data object Simpan : TugasEvent
    data class Hapus(val id: Long) : TugasEvent
    data class MulaiUbah(val tugas: Tugas) : TugasEvent
    data object BatalUbah : TugasEvent
    data class ToggleStatusSelesai(val tugas: Tugas) : TugasEvent
}
