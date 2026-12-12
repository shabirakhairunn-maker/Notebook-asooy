package com.example.notebookasooy.ui.tugas

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.notebookasooy.data.DAFTAR_KATEGORI
import com.example.notebookasooy.data.FormatWaktu
import com.example.notebookasooy.data.StatusTugas
import java.util.Calendar

/**
 * Layar form untuk menambah / mengedit tugas atau catatan.
 * Setelah Simpan (atau Batal / tombol Kembali) otomatis kembali ke Beranda.
 * Di tablet, form dibatasi lebarnya dan diletakkan di tengah.
 */
@Composable
fun FormScreen(state: TugasUiState, onEvent: (TugasEvent) -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = { onEvent(TugasEvent.Kembali) }) { Text("← Kembali ke Beranda") }
            FormCard(state.form, state.pesanError, onEvent)
        }
    }
}

@Composable
private fun FormCard(form: FormTugas, pesanError: String?, onEvent: (TugasEvent) -> Unit) {
    val context = LocalContext.current
    val izin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) izin.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (form.id == null) "Tambah Tugas / Catatan Baru" else "Edit Tugas / Catatan",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = form.judul,
                onValueChange = { onEvent(TugasEvent.IsiJudul(it)) },
                label = { Text("Judul tugas / catatan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Label("Kategori:")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DAFTAR_KATEGORI.forEach { k ->
                    FilterChip(
                        selected = form.kategori == k,
                        onClick = { onEvent(TugasEvent.PilihKategori(k)) },
                        label = { Text(k) }
                    )
                }
            }

            Label("Status:")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusTugas.entries.forEach { s ->
                    FilterChip(
                        selected = form.status == s,
                        onClick = { onEvent(TugasEvent.PilihStatusForm(s)) },
                        label = { Text(s.label) }
                    )
                }
            }

            Label("Deadline (hari dikumpulkan):")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolWaktu("📅 ${FormatWaktu.tanggal(form.deadline)}", Modifier.weight(1.6f)) {
                    pilihTanggal(context, form.deadline) { onEvent(TugasEvent.AturDeadline(it)) }
                }
                TombolWaktu("⏰ ${FormatWaktu.jam(form.deadline)}", Modifier.weight(1f)) {
                    pilihJam(context, form.deadline) { onEvent(TugasEvent.AturDeadline(it)) }
                }
            }

            Label("Pengingat / alarm (kapan mau mulai mengerjakan):")
            val p = form.pengingat
            if (p == null) {
                OutlinedButton(
                    onClick = {
                        mintaIzinNotifikasi()
                        onEvent(TugasEvent.AturPengingat(pengingatBawaan(form.deadline)))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("🔔 Atur pengingat", fontSize = 13.sp) }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TombolWaktu("📅 ${FormatWaktu.tanggal(p)}", Modifier.weight(1.6f)) {
                        pilihTanggal(context, p) { onEvent(TugasEvent.AturPengingat(it)) }
                    }
                    TombolWaktu("⏰ ${FormatWaktu.jam(p)}", Modifier.weight(1f)) {
                        pilihJam(context, p) { onEvent(TugasEvent.AturPengingat(it)) }
                    }
                    TextButton(onClick = { onEvent(TugasEvent.AturPengingat(null)) }) { Text("Hapus") }
                }
            }

            (form.error ?: pesanError)?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onEvent(TugasEvent.Simpan) },
                    enabled = form.valid,
                    modifier = Modifier.weight(1f)
                ) { Text(if (form.id == null) "Simpan" else "Perbarui") }
                OutlinedButton(onClick = { onEvent(TugasEvent.Kembali) }) { Text("Batal") }
            }
        }
    }
}

@Composable
private fun Label(teks: String) {
    Text(teks, fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun TombolWaktu(teks: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) { Text(teks, fontSize = 12.sp, maxLines = 1) }
}

// ============================ PICKER TANGGAL & JAM ============================

/** Pengingat bawaan: 2 hari sebelum deadline jam 09:00 (kalau sudah lewat, 1 jam sebelum deadline). */
private fun pengingatBawaan(deadline: Long): Long {
    val kandidat = Calendar.getInstance().apply {
        timeInMillis = deadline
        add(Calendar.DAY_OF_YEAR, -2)
        set(Calendar.HOUR_OF_DAY, 9)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    return if (kandidat > System.currentTimeMillis()) kandidat else deadline - 60 * 60 * 1000L
}

private fun pilihTanggal(context: Context, awal: Long, onPilih: (Long) -> Unit) {
    val cal = Calendar.getInstance().apply { timeInMillis = awal }
    android.app.DatePickerDialog(
        context,
        { _, tahun, bulan, hari ->
            val hasil = Calendar.getInstance().apply {
                timeInMillis = awal
                set(Calendar.YEAR, tahun)
                set(Calendar.MONTH, bulan)
                set(Calendar.DAY_OF_MONTH, hari)
            }
            onPilih(hasil.timeInMillis)
        },
        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}

private fun pilihJam(context: Context, awal: Long, onPilih: (Long) -> Unit) {
    val cal = Calendar.getInstance().apply { timeInMillis = awal }
    android.app.TimePickerDialog(
        context,
        { _, jam, menit ->
            val hasil = Calendar.getInstance().apply {
                timeInMillis = awal
                set(Calendar.HOUR_OF_DAY, jam)
                set(Calendar.MINUTE, menit)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            onPilih(hasil.timeInMillis)
        },
        cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
    ).show()
}
