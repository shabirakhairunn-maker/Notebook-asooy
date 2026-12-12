package com.example.notebookasooy.ui.tugas

import com.example.notebookasooy.data.StatusTugas
import com.example.notebookasooy.data.TugasItem
import java.util.Calendar

/** Layar yang sedang tampil. Alur: SPLASH -> BERANDA <-> FORM. */
enum class Layar { SPLASH, BERANDA, FORM }

/** Isi form input. [id] null berarti tugas baru, selain itu sedang mengedit. */
data class FormTugas(
    val id: Int? = null,
    val judul: String = "",
    val kategori: String = "Kuliah",
    val status: StatusTugas = StatusTugas.DIKERJAKAN,
    val deadline: Long = besokPagi(),
    val pengingat: Long? = null
) {
    val error: String?
        get() = when {
            pengingat != null && pengingat > deadline -> "Pengingat harus sebelum deadline"
            pengingat != null && pengingat < System.currentTimeMillis() -> "Waktu pengingat sudah lewat"
            else -> null
        }

    val valid: Boolean get() = judul.isNotBlank() && error == null
}

data class TugasUiState(
    val layar: Layar = Layar.SPLASH,
    val daftar: List<TugasItem> = emptyList(),
    val form: FormTugas = FormTugas(),
    val pesanError: String? = null,
    val isLoading: Boolean = false
)

fun besokPagi(): Long = Calendar.getInstance().apply {
    add(Calendar.DAY_OF_YEAR, 1)
    set(Calendar.HOUR_OF_DAY, 8)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis
