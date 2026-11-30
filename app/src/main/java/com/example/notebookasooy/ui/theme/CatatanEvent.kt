package com.example.notebookasooy.ui.theme

import com.example.notebookasooy.data.Catatan

sealed interface CatatanEvent {
    data class CariCatatan(val query: String) : CatatanEvent
    data class PilihKategori(val kategori: String) : CatatanEvent
    data class SimpanCatatan(
        val id: Int? = null,
        val judul: String,
        val isi: String,
        val kategori: String
    ) : CatatanEvent
    data class HapusCatatan(val id: Int) : CatatanEvent
    data class EditCatatan(val catatan: Catatan) : CatatanEvent
    object BukaDialogTambah : CatatanEvent
    object TutupDialog : CatatanEvent
}
