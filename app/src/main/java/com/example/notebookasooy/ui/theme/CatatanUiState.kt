package com.example.notebookasooy.ui.theme

import com.example.notebookasooy.data.Catatan

data class CatatanUiState(
    val daftarCatatan: List<Catatan> = emptyList(),
    val searchQuery: String = "",
    val kategoriDipilih: String = "Semua",
    val isDialogBuka: Boolean = false,
    val catatanDisunting: Catatan? = null,
    val isLoading: Boolean = false,
    val daftarKategori: List<CatatanCategory> = listOf(
        CatatanCategory("Semua", 0xFF673AB7),
        CatatanCategory("Pribadi", 0xFFE91E63),
        CatatanCategory("Kuliah", 0xFF2196F3),
        CatatanCategory("Ide", 0xFFFF9800)
    )
)

data class CatatanCategory(
    val nama: String,
    val warnaHex: Long
)
