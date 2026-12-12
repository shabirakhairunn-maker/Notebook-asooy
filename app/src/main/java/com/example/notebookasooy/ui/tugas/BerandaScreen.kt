package com.example.notebookasooy.ui.tugas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notebookasooy.data.FormatWaktu
import com.example.notebookasooy.data.StatusTugas
import com.example.notebookasooy.data.TugasItem

private val TeksGelap = Color(0xFF1C1B1F)
private val Merah = Color(0xFFC62828)

private fun warnaStatus(s: StatusTugas): Color = when (s) {
    StatusTugas.DIKERJAKAN -> Color(0xFFFFCDD2)
    StatusTugas.PROSES -> Color(0xFFFFF59D)
    StatusTugas.SELESAI -> Color(0xFFC8E6C9)
}

/**
 * Beranda: ringkasan, tugas yang baru ditambahkan, tugas yang belum selesai,
 * dan riwayat tugas yang sudah selesai. Tombol "Tambah" membuka layar form.
 * Grid adaptif: 1 kolom di HP, beberapa kolom di tablet.
 */
@Composable
fun BerandaScreen(state: TugasUiState, onEvent: (TugasEvent) -> Unit) {
    val daftar = state.daftar
    val belum = remember(daftar) {
        daftar.filter { it.status != StatusTugas.SELESAI }.sortedBy { it.deadline }
    }
    val selesai = remember(daftar) {
        daftar.filter { it.status == StatusTugas.SELESAI }.sortedByDescending { it.id }
    }
    val baru = remember(daftar) { daftar.sortedByDescending { it.id }.take(3) }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            penuh("header") { HeaderBeranda() }
            penuh("ringkasan") { Ringkasan(belum.size, selesai.size, daftar.size) }

            state.pesanError?.let { pesan ->
                penuh("error") {
                    Text(pesan, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }

            if (daftar.isEmpty()) {
                penuh("kosong") { KosongView() }
            } else {
                penuh("judul-baru") { JudulBagian("🆕 Baru ditambahkan") }
                items(baru, key = { "baru-${it.id}" }) { t ->
                    BarisRingkas(t) { onEvent(TugasEvent.BukaForm(t)) }
                }

                penuh("judul-belum") { JudulBagian("⏳ Belum selesai (${belum.size})") }
                if (belum.isEmpty()) {
                    penuh("belum-kosong") { TeksPetunjuk("Semua tugas sudah selesai. Mantap! 🎉") }
                } else {
                    items(belum, key = { "belum-${it.id}" }) { t -> KartuTugas(t, onEvent) }
                }

                penuh("judul-selesai") { JudulBagian("✅ Riwayat selesai (${selesai.size})") }
                if (selesai.isEmpty()) {
                    penuh("selesai-kosong") { TeksPetunjuk("Belum ada tugas yang selesai.") }
                } else {
                    items(selesai, key = { "selesai-${it.id}" }) { t -> KartuTugas(t, onEvent) }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { onEvent(TugasEvent.BukaForm(null)) },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Tambah Tugas / Catatan") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }
}

/** Satu item yang memenuhi lebar penuh grid. */
private fun LazyGridScope.penuh(key: String, isi: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { isi() }
}

@Composable
private fun HeaderBeranda() {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Text(
            "Notebook Asooy 📝",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Hari ini: ${FormatWaktu.hari(System.currentTimeMillis())}",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
private fun Ringkasan(belum: Int, selesai: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        KotakAngka("Belum selesai", belum, Color(0xFFFFCDD2), Modifier.weight(1f))
        KotakAngka("Selesai", selesai, Color(0xFFC8E6C9), Modifier.weight(1f))
        KotakAngka("Total", total, Color(0xFFE1BEE7), Modifier.weight(1f))
    }
}

@Composable
private fun KotakAngka(label: String, angka: Int, warna: Color, modifier: Modifier) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = warna, contentColor = TeksGelap),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$angka", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun JudulBagian(teks: String) {
    Text(
        teks,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun TeksPetunjuk(teks: String) {
    Text(teks, fontSize = 12.sp, color = Color.Gray)
}

@Composable
private fun KosongView() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🎈", fontSize = 40.sp)
        Text("Belum ada tugas", fontWeight = FontWeight.Bold)
        Text(
            "Tekan tombol Tambah untuk membuat tugas pertamamu.",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

/** Baris ringkas untuk bagian "Baru ditambahkan". */
@Composable
private fun BarisRingkas(t: TugasItem, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.size(12.dp).background(warnaStatus(t.status), CircleShape))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    t.judul,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${t.kategori} · ${FormatWaktu.lengkap(t.deadline)}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(t.status.label, fontSize = 11.sp)
        }
    }
}

/** Kartu lengkap: edit membuka form, status bisa diubah langsung dari kartu. */
@Composable
private fun KartuTugas(t: TugasItem, onEvent: (TugasEvent) -> Unit) {
    val terlambat = t.status != StatusTugas.SELESAI && t.deadline < System.currentTimeMillis()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = warnaStatus(t.status),
            contentColor = TeksGelap
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) { Text(t.kategori, fontSize = 11.sp) }
                    if (terlambat) {
                        Text("Terlambat", color = Merah, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row {
                    IconButton(onClick = { onEvent(TugasEvent.BukaForm(t)) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { onEvent(TugasEvent.Hapus(t.id)) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Merah)
                    }
                }
            }

            Column(
                modifier = Modifier.padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(t.judul, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("📅 Deadline: ${FormatWaktu.lengkap(t.deadline)}", fontSize = 12.sp)
                t.pengingat?.let {
                    Text("🔔 Pengingat: ${FormatWaktu.lengkap(it)}", fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusTugas.entries.forEach { s ->
                        FilterChip(
                            selected = t.status == s,
                            onClick = { onEvent(TugasEvent.UbahStatus(t.id, s)) },
                            label = { Text(s.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = TeksGelap,
                                selectedContainerColor = Color.White,
                                selectedLabelColor = TeksGelap
                            )
                        )
                    }
                }
            }
        }
    }
}
