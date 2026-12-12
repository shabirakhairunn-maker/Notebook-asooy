package com.example.notebookasooy.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Pilihan status tugas. */
enum class StatusTugas(val label: String) {
    DIKERJAKAN("Dikerjakan"),
    PROSES("Proses"),
    SELESAI("Selesai");

    companion object {
        fun dariLabel(label: String) = entries.firstOrNull { it.label == label } ?: DIKERJAKAN
    }
}

val DAFTAR_KATEGORI = listOf("Pribadi", "Kuliah", "Ide" , "Catatan")

/**
 * Gabungan satu baris tabel `tugas` dan satu baris tabel `jadwal`.
 * [deadline] dan [pengingat] disimpan sebagai epoch millis (tanggal + jam sekaligus).
 */
data class TugasItem(
    val id: Int,
    val judul: String,
    val kategori: String,
    val status: StatusTugas,
    val deadline: Long,
    val pengingat: Long?
)

object FormatWaktu {
    private val lokal = Locale.forLanguageTag("id-ID")
    fun lengkap(ms: Long): String =
        SimpleDateFormat("EEEE, dd MMM yyyy · HH:mm", lokal).format(Date(ms))
    fun tanggal(ms: Long): String =
        SimpleDateFormat("EEE, dd MMM yyyy", lokal).format(Date(ms))
    fun hari(ms: Long): String =
        SimpleDateFormat("EEEE, dd MMM yyyy", lokal).format(Date(ms))
    fun jam(ms: Long): String =
        SimpleDateFormat("HH:mm", lokal).format(Date(ms))
}
