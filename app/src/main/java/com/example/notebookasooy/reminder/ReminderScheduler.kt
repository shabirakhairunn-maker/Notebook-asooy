package com.example.notebookasooy.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.notebookasooy.MainActivity
import com.example.notebookasooy.data.StatusTugas
import com.example.notebookasooy.data.TugasDbHelper

/**
 * Mengatur alarm pengingat dengan AlarmManager.setAlarmClock(), sehingga tetap berbunyi
 * tepat waktu walaupun HP sedang hemat daya, dan tidak butuh izin "exact alarm".
 */
object ReminderScheduler {
    const val EXTRA_ID = "tugas_id"
    const val EXTRA_JUDUL = "tugas_judul"
    const val EXTRA_DEADLINE = "tugas_deadline"

    fun jadwalkan(context: Context, id: Int, judul: String, deadline: Long, waktuPengingat: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val bukaApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        am.setAlarmClock(
            AlarmManager.AlarmClockInfo(waktuPengingat, bukaApp),
            pendingReceiver(context, id, judul, deadline)
        )
    }

    fun batalkan(context: Context, id: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingReceiver(context, id, "", 0L))
    }

    /** Dipanggil setelah HP restart, karena semua alarm hilang saat reboot. */
    fun jadwalkanUlangSemua(context: Context) {
        val now = System.currentTimeMillis()
        TugasDbHelper(context.applicationContext).semuaTugas().forEach { t ->
            val p = t.pengingat
            if (t.status != StatusTugas.SELESAI && p != null && p > now) {
                try {
                    jadwalkan(context, t.id, t.judul, t.deadline, p)
                } catch (e: Exception) {
                    Log.w("ReminderScheduler", "Gagal memasang ulang alarm ${t.id}", e)
                }
            }
        }
    }

    private fun pendingReceiver(context: Context, id: Int, judul: String, deadline: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_JUDUL, judul)
            putExtra(EXTRA_DEADLINE, deadline)
        }
        return PendingIntent.getBroadcast(
            context, id, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}
