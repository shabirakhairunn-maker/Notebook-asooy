package com.example.notebookasooy.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CatatanRepository bertindak sebagai sumber data tunggal (Single Source of Truth) untuk fitur catatan.
 * Mengelola penyimpanan dalam memori (in-memory data source) serta menyediakan StateFlow untuk reaktivitas data.
 */
class CatatanRepository {
    private val data = mutableListOf<Catatan>()
    private var idBerikutnya = 1

    private val _catatan = MutableStateFlow<List<Catatan>>(emptyList())
    val catatan: StateFlow<List<Catatan>> = _catatan.asStateFlow()

    init {
        // Data sampel awal
        data.addAll(
            listOf(
                Catatan(
                    id = idBerikutnya++,
                    judul = "Rencana Belajar Android",
                    isi = "Pelajari Jetpack Compose, ViewModel, StateFlow, dan MVI Architecture.",
                    tanggal = formatTanggal(),
                    kategori = "Kuliah"
                ),
                Catatan(
                    id = idBerikutnya++,
                    judul = "Belanja Bahan Dapur",
                    isi = "Membeli buah segar, sayuran hijau, susu kotak, dan roti tawar.",
                    tanggal = formatTanggal(),
                    kategori = "Pribadi"
                ),
                Catatan(
                    id = idBerikutnya++,
                    judul = "Ide Fitur Notebook Asooy",
                    isi = "Desain tampilan UI dengan palet warna cerah, beragam, dan estetik.",
                    tanggal = formatTanggal(),
                    kategori = "Ide"
                )
            )
        )
        _catatan.value = data.toList()
    }

    /**
     * Mensimulasikan pemuatan data awal dari repository.
     */
    suspend fun muatAwal() {
        delay(200)
        _catatan.value = data.toList()
    }

    /**
     * Menambahkan catatan baru ke dalam repositori.
     */
    suspend fun tambah(judul: String, isi: String, kategori: String) {
        delay(100)
        val catatanBaru = Catatan(
            id = idBerikutnya++,
            judul = judul,
            isi = isi,
            tanggal = formatTanggal(),
            kategori = kategori
        )
        data.add(0, catatanBaru)
        _catatan.value = data.toList()
    }

    /**
     * Mengedit catatan berdasarkan ID.
     */
    suspend fun edit(id: Int, judul: String, isi: String, kategori: String) {
        delay(100)
        val index = data.indexOfFirst { it.id == id }
        if (index != -1) {
            data[index] = data[index].copy(
                judul = judul,
                isi = isi,
                kategori = kategori,
                tanggal = formatTanggal()
            )
            _catatan.value = data.toList()
        }
    }

    /**
     * Menghapus catatan berdasarkan ID tertentu.
     */
    suspend fun hapus(id: Int) {
        delay(100)
        data.removeAll { it.id == id }
        _catatan.value = data.toList()
    }

    private fun formatTanggal(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}
