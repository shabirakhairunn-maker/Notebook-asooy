package com.example.notebookasooy.data

import android.content.Context
import android.util.Log
import com.example.notebookasooy.reminder.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Sumber data tunggal untuk tugas. Data permanen di SQLite, dan setiap perubahan
 * otomatis menyesuaikan alarm pengingat.
 */
class TugasRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db = TugasDbHelper(appContext)

    private val _tugas = MutableStateFlow<List<TugasItem>>(emptyList())
    val tugas: StateFlow<List<TugasItem>> = _tugas.asStateFlow()

    suspend fun muat() = withContext(Dispatchers.IO) {
        _tugas.value = db.semuaTugas()
    }

    suspend fun tambah(
        judul: String, kategori: String, status: StatusTugas,
        deadline: Long, pengingat: Long?
    ) = withContext(Dispatchers.IO) {
        val id = db.tambah(judul, kategori, status, deadline, pengingat)
        sinkronAlarm(TugasItem(id, judul, kategori, status, deadline, pengingat))
        _tugas.value = db.semuaTugas()
    }

    suspend fun ubah(
        id: Int, judul: String, kategori: String, status: StatusTugas,
        deadline: Long, pengingat: Long?
    ) = withContext(Dispatchers.IO) {
        db.ubah(id, judul, kategori, status, deadline, pengingat)
        sinkronAlarm(TugasItem(id, judul, kategori, status, deadline, pengingat))
        _tugas.value = db.semuaTugas()
    }

    suspend fun ubahStatus(id: Int, status: StatusTugas) = withContext(Dispatchers.IO) {
        db.ubahStatus(id, status)
        val daftar = db.semuaTugas()
        _tugas.value = daftar
        daftar.firstOrNull { it.id == id }?.let { sinkronAlarm(it) }
    }

    suspend fun hapus(id: Int) = withContext(Dispatchers.IO) {
        db.hapus(id)
        ReminderScheduler.batalkan(appContext, id)
        _tugas.value = db.semuaTugas()
    }

    /** Alarm hanya aktif jika tugas belum selesai dan waktu pengingat masih di masa depan. */
    private fun sinkronAlarm(t: TugasItem) {
        // Kegagalan memasang alarm tidak boleh membatalkan penyimpanan tugas / membuat aplikasi tertutup.
        try {
            val p = t.pengingat
            if (t.status != StatusTugas.SELESAI && p != null && p > System.currentTimeMillis()) {
                ReminderScheduler.jadwalkan(appContext, t.id, t.judul, t.deadline, p)
            } else {
                ReminderScheduler.batalkan(appContext, t.id)
            }
        } catch (e: Exception) {
            Log.w("TugasRepository", "Gagal mengatur alarm untuk tugas ${t.id}", e)
        }
    }
}
