package com.example.notebookasooy.data

data class Catatan(
    val id: Int = 0,
    val judul: String,
    val isi: String,
    val tanggal: String = "",
    val kategori: String = "Umum"
)
