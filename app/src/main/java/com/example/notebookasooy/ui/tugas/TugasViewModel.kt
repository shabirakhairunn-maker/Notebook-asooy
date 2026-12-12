package com.example.notebookasooy.ui.tugas

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.notebookasooy.data.TugasRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TugasViewModel(private val repository: TugasRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TugasUiState())
    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                repository.muat()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal memuat data", e)
                _uiState.update { it.copy(pesanError = "Gagal memuat data: ${e.message}") }
            }
            repository.tugas.collect { list ->
                _uiState.update { it.copy(daftar = list, isLoading = false) }
            }
        }
    }

    fun onEvent(event: TugasEvent) {
        when (event) {
            // ---------- navigasi ----------
            is TugasEvent.SplashSelesai ->
                _uiState.update { if (it.layar == Layar.SPLASH) it.copy(layar = Layar.BERANDA) else it }

            is TugasEvent.BukaForm -> {
                val t = event.tugas
                val form = if (t == null) {
                    FormTugas()
                } else {
                    FormTugas(
                        id = t.id,
                        judul = t.judul,
                        kategori = t.kategori,
                        status = t.status,
                        deadline = t.deadline,
                        // pengingat yang sudah lewat tidak dibawa ke form
                        pengingat = t.pengingat?.takeIf { p -> p > System.currentTimeMillis() }
                    )
                }
                _uiState.update { it.copy(layar = Layar.FORM, form = form, pesanError = null) }
            }

            is TugasEvent.Kembali ->
                _uiState.update { it.copy(layar = Layar.BERANDA, form = FormTugas(), pesanError = null) }

            // ---------- isi form ----------
            is TugasEvent.IsiJudul -> ubahForm { it.copy(judul = event.judul) }
            is TugasEvent.PilihKategori -> ubahForm { it.copy(kategori = event.kategori) }
            is TugasEvent.PilihStatusForm -> ubahForm { it.copy(status = event.status) }
            is TugasEvent.AturDeadline -> ubahForm { it.copy(deadline = event.waktu) }
            is TugasEvent.AturPengingat -> ubahForm { it.copy(pengingat = event.waktu) }

            is TugasEvent.Simpan -> {
                val f = _uiState.value.form
                if (!f.valid) return
                viewModelScope.launch {
                    try {
                        val judul = f.judul.trim()
                        if (f.id == null) {
                            repository.tambah(judul, f.kategori, f.status, f.deadline, f.pengingat)
                        } else {
                            repository.ubah(f.id, judul, f.kategori, f.status, f.deadline, f.pengingat)
                        }
                        // Setelah tersimpan, kembali ke beranda
                        _uiState.update {
                            it.copy(layar = Layar.BERANDA, form = FormTugas(), pesanError = null)
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "Gagal menyimpan", e)
                        _uiState.update { it.copy(pesanError = "Gagal menyimpan: ${e.message}") }
                    }
                }
            }

            // ---------- aksi di kartu ----------
            is TugasEvent.Hapus -> aman("menghapus") { repository.hapus(event.id) }
            is TugasEvent.UbahStatus -> aman("mengubah status") { repository.ubahStatus(event.id, event.status) }
        }
    }

    private fun ubahForm(blok: (FormTugas) -> FormTugas) {
        _uiState.update { it.copy(form = blok(it.form)) }
    }

    private fun aman(aksi: String, blok: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                blok()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal $aksi", e)
                _uiState.update { it.copy(pesanError = "Gagal $aksi: ${e.message}") }
            }
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TugasViewModel(TugasRepository(context.applicationContext)) as T
    }

    private companion object {
        const val TAG = "TugasViewModel"
    }
}
