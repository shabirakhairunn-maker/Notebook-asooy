package com.example.notebookasooy.ui.tugas

import com.example.notebookasooy.data.StatusTugas
import com.example.notebookasooy.data.TugasItem

sealed interface TugasEvent {
    // --- navigasi ---
    object SplashSelesai : TugasEvent
    /** Buka layar form. [tugas] null = tambah baru, selain itu = edit. */
    data class BukaForm(val tugas: TugasItem?) : TugasEvent
    /** Kembali ke beranda tanpa menyimpan. */
    object Kembali : TugasEvent

    // --- isi form ---
    data class IsiJudul(val judul: String) : TugasEvent
    data class PilihKategori(val kategori: String) : TugasEvent
    data class PilihStatusForm(val status: StatusTugas) : TugasEvent
    data class AturDeadline(val waktu: Long) : TugasEvent
    data class AturPengingat(val waktu: Long?) : TugasEvent
    object Simpan : TugasEvent

    // --- aksi di kartu tugas ---
    data class Hapus(val id: Int) : TugasEvent
    data class UbahStatus(val id: Int, val status: StatusTugas) : TugasEvent
}
