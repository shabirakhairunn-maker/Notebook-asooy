package com.example.notebookasooy.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Database SQLite "notebook_asooy.db" berisi 2 tabel (masing-masing 4 kolom):
 *  1. tugas  (id, judul, kategori, status)
 *  2. jadwal (id, tugas_id, deadline, pengingat)  -> tugas_id = FK ke tugas.id
 * deadline & pengingat berisi tanggal + jam dalam bentuk epoch millis.
 */
class TugasDbHelper(context: Context) :
    SQLiteOpenHelper(context, "notebook_asooy.db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE tugas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                judul TEXT NOT NULL,
                kategori TEXT NOT NULL,
                status TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE jadwal (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                tugas_id INTEGER NOT NULL UNIQUE,
                deadline INTEGER NOT NULL,
                pengingat INTEGER,
                FOREIGN KEY (tugas_id) REFERENCES tugas(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS jadwal")
        db.execSQL("DROP TABLE IF EXISTS tugas")
        onCreate(db)
    }

    fun semuaTugas(): List<TugasItem> {
        val sql = """
            SELECT t.id, t.judul, t.kategori, t.status, j.deadline, j.pengingat
            FROM tugas t JOIN jadwal j ON j.tugas_id = t.id
            ORDER BY j.deadline ASC
        """.trimIndent()
        return readableDatabase.rawQuery(sql, null).use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        TugasItem(
                            id = c.getInt(0),
                            judul = c.getString(1),
                            kategori = c.getString(2),
                            status = StatusTugas.dariLabel(c.getString(3)),
                            deadline = c.getLong(4),
                            pengingat = if (c.isNull(5)) null else c.getLong(5)
                        )
                    )
                }
            }
        }
    }

    /** Menyimpan tugas + jadwalnya sekaligus (satu transaksi). Mengembalikan id tugas baru. */
    fun tambah(
        judul: String, kategori: String, status: StatusTugas,
        deadline: Long, pengingat: Long?
    ): Int {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val id = db.insertOrThrow("tugas", null, nilaiTugas(judul, kategori, status)).toInt()
            val jadwal = nilaiJadwal(deadline, pengingat).apply { put("tugas_id", id) }
            db.insertOrThrow("jadwal", null, jadwal)
            db.setTransactionSuccessful()
            return id
        } finally {
            db.endTransaction()
        }
    }

    fun ubah(
        id: Int, judul: String, kategori: String, status: StatusTugas,
        deadline: Long, pengingat: Long?
    ) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val arg = arrayOf(id.toString())
            db.update("tugas", nilaiTugas(judul, kategori, status), "id = ?", arg)
            db.update("jadwal", nilaiJadwal(deadline, pengingat), "tugas_id = ?", arg)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun ubahStatus(id: Int, status: StatusTugas) {
        val v = ContentValues().apply { put("status", status.label) }
        writableDatabase.update("tugas", v, "id = ?", arrayOf(id.toString()))
    }

    /** Baris jadwal ikut terhapus otomatis (ON DELETE CASCADE). */
    fun hapus(id: Int) {
        writableDatabase.delete("tugas", "id = ?", arrayOf(id.toString()))
    }

    private fun nilaiTugas(judul: String, kategori: String, status: StatusTugas) =
        ContentValues().apply {
            put("judul", judul)
            put("kategori", kategori)
            put("status", status.label)
        }

    private fun nilaiJadwal(deadline: Long, pengingat: Long?) =
        ContentValues().apply {
            put("deadline", deadline)
            if (pengingat != null) put("pengingat", pengingat) else putNull("pengingat")
        }
}
