package com.example.notebookasooy.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notebookasooy.data.CatatanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatatanViewModel(
    private val repository: CatatanRepository = CatatanRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.muatAwal()
            repository.catatan.collect { list ->
                _uiState.update { currentState ->
                    currentState.copy(
                        daftarCatatan = list,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.CariCatatan -> {
                _uiState.update { it.copy(searchQuery = event.query) }
            }
            is CatatanEvent.PilihKategori -> {
                _uiState.update { it.copy(kategoriDipilih = event.kategori) }
            }
            is CatatanEvent.BukaDialogTambah -> {
                _uiState.update { it.copy(isDialogBuka = true, catatanDisunting = null) }
            }
            is CatatanEvent.EditCatatan -> {
                _uiState.update { it.copy(isDialogBuka = true, catatanDisunting = event.catatan) }
            }
            is CatatanEvent.TutupDialog -> {
                _uiState.update { it.copy(isDialogBuka = false, catatanDisunting = null) }
            }
            is CatatanEvent.SimpanCatatan -> {
                viewModelScope.launch {
                    if (event.id != null) {
                        repository.edit(
                            id = event.id,
                            judul = event.judul,
                            isi = event.isi,
                            kategori = event.kategori
                        )
                    } else {
                        repository.tambah(
                            judul = event.judul,
                            isi = event.isi,
                            kategori = event.kategori
                        )
                    }
                    _uiState.update { it.copy(isDialogBuka = false, catatanDisunting = null) }
                }
            }
            is CatatanEvent.HapusCatatan -> {
                viewModelScope.launch {
                    repository.hapus(event.id)
                }
            }
        }
    }
}
