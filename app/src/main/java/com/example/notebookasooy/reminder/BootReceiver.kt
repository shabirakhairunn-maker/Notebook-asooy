package com.example.notebookasooy.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Memasang ulang semua alarm setelah HP/tablet dinyalakan kembali. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        Thread {
            try {
                ReminderScheduler.jadwalkanUlangSemua(context)
            } finally {
                pending.finish()
            }
        }.start()
    }
}
