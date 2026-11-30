package com.example.notebookasooy.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notebookasooy.data.Catatan

fun getWarnaKategori(kategori: String): Color {
    return when (kategori) {
        "Kuliah" -> Color(0xFFFFCDD2) // Soft Rose Pink
        "Pribadi" -> Color(0xFFC8E6C9) // Soft Mint Green
        "Ide" -> Color(0xFFE1BEE7) // Lavender
        else -> Color(0xFFFFF59D) // Soft Sunshine Yellow
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanScreen(
    viewModel: CatatanViewModel = remember { CatatanViewModel() }
) {
    val state by viewModel.uiState.collectAsState()

    // Form input state
    var inputJudul by remember { mutableStateOf("") }
    var inputIsi by remember { mutableStateOf("") }
    var inputKategori by remember { mutableStateOf("Kuliah") }
    var editId by remember { mutableStateOf<Int?>(null) }

    // Update form saat mengedit catatan
    state.catatanDisunting?.let { catatan ->
        if (editId != catatan.id) {
            inputJudul = catatan.judul
            inputIsi = catatan.isi
            inputKategori = catatan.kategori
            editId = catatan.id
        }
    }

    // Filter catatan berdasarkan query pencarian & kategori
    val filteredCatatan = state.daftarCatatan.filter { catatan ->
        val matchQuery = catatan.judul.contains(state.searchQuery, ignoreCase = true) ||
                catatan.isi.contains(state.searchQuery, ignoreCase = true)
        val matchKategori = state.kategoriDipilih == "Semua" || catatan.kategori == state.kategoriDipilih
        matchQuery && matchKategori
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Notebook Asooy",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 22.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "📝", fontSize = 20.sp)
                        }
                        Text(
                            text = "Layar membaca state. Tombol hanya mengirim event ke ViewModel.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            lineHeight = 14.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Form Input Kolom Kebawah (Sesuai Desain Foto)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (editId == null) "Tambah Catatan Baru" else "Edit Catatan",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = inputJudul,
                            onValueChange = { inputJudul = it },
                            label = { Text("Judul") },
                            placeholder = { Text("Masukkan judul catatan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = inputIsi,
                            onValueChange = { inputIsi = it },
                            label = { Text("Isi catatan") },
                            placeholder = { Text("Tulis isi catatan di sini...") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Pilihan Kategori Form
                        Text(
                            text = "Kategori:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.daftarKategori.filter { it.nama != "Semua" }) { cat ->
                                val isSelected = cat.nama == inputKategori
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { inputKategori = cat.nama },
                                    label = { Text(cat.nama, fontSize = 12.sp) },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        // Tombol Simpan / Perbarui
                        Button(
                            onClick = {
                                if (inputJudul.isNotBlank()) {
                                    viewModel.onEvent(
                                        CatatanEvent.SimpanCatatan(
                                            id = editId,
                                            judul = inputJudul,
                                            isi = inputIsi,
                                            kategori = inputKategori
                                        )
                                    )
                                    inputJudul = ""
                                    inputIsi = ""
                                    editId = null
                                }
                            },
                            enabled = inputJudul.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = if (editId == null) "Simpan" else "Perbarui",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        if (state.isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar & Filter Kategori Baris
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.onEvent(CatatanEvent.CariCatatan(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cari catatan...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onEvent(CatatanEvent.CariCatatan("")) }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus Pencarian"
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.daftarKategori) { cat ->
                            val isSelected = state.kategoriDipilih == cat.nama
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onEvent(CatatanEvent.PilihKategori(cat.nama)) },
                                label = { Text(cat.nama, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(cat.warnaHex),
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }
                }
            }

            // List Catatan Kolom Kebawah (LazyColumn Items)
            if (filteredCatatan.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🎈", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Belum Ada Catatan",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            } else {
                items(filteredCatatan, key = { it.id }) { catatan ->
                    CatatanItemCard(
                        catatan = catatan,
                        onEdit = {
                            inputJudul = catatan.judul
                            inputIsi = catatan.isi
                            inputKategori = catatan.kategori
                            editId = catatan.id
                            viewModel.onEvent(CatatanEvent.EditCatatan(catatan))
                        },
                        onDelete = { viewModel.onEvent(CatatanEvent.HapusCatatan(catatan.id)) }
                    )
                }
            }
        }
    }
}

@Composable
fun CatatanItemCard(
    catatan: Catatan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cardBgColor = getWarnaKategori(catatan.kategori)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = catatan.kategori,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF263238),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color(0xFF37474F),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = catatan.judul,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF333333),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = catatan.isi,
                fontSize = 13.sp,
                color = Color(0xFF424242),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = catatan.tanggal,
                fontSize = 10.sp,
                color = Color.DarkGray
            )
        }
    }
}
