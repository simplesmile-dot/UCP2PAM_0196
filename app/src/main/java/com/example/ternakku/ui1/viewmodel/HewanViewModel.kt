package com.example.ternakku.ui1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val items: List<HewanDto> = emptyList(),
    val filteredItems: List<HewanDto> = emptyList(),
    val selectedHewan: HewanDto? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null
)

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun loadAllHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            hewanRepository.getAllHewan().fold(
                onSuccess = { list ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        items = list,
                        filteredItems = filterList(list, _uiState.value.searchQuery),
                        errorMessage = null
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Gagal memuat data hewan"
                    )
                }
            )
        }
    }

    fun loadHewanById(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            hewanRepository.getHewanById(id).fold(
                onSuccess = { item ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedHewan = item,
                        errorMessage = null
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Gagal memuat detail hewan"
                    )
                }
            )
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.trim().toDoubleOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga < 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, jenis, dan harga valid wajib diisi"
            )
            return
        }

        val cleanTanggal = tanggalLahir?.trim()?.takeIf { it.isNotEmpty() }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                actionSuccessMessage = null
            )
            val result = hewanRepository.createHewan(
                HewanRequest(
                    nama = nama.trim(),
                    jenis = jenis.trim(),
                    tanggalLahir = cleanTanggal,
                    harga = harga,
                    status = status.trim()
                )
            )
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionSuccessMessage = "Data hewan berhasil ditambahkan",
                        errorMessage = null
                    )
                    loadAllHewan()
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Gagal menambah data hewan"
                    )
                }
            )
        }
    }

    fun updateHewan(
        id: String,
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.trim().toDoubleOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga < 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, jenis, dan harga valid wajib diisi"
            )
            return
        }

        val cleanTanggal = tanggalLahir?.trim()?.takeIf { it.isNotEmpty() }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                actionSuccessMessage = null
            )
            val result = hewanRepository.updateHewan(
                id = id,
                request = HewanRequest(
                    nama = nama.trim(),
                    jenis = jenis.trim(),
                    tanggalLahir = cleanTanggal,
                    harga = harga,
                    status = status.trim()
                )
            )
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionSuccessMessage = "Data hewan berhasil diperbarui",
                        errorMessage = null
                    )
                    loadAllHewan()
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Gagal memperbarui data hewan"
                    )
                }
            )
        }
    }

    fun deleteHewan(id: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            hewanRepository.deleteHewan(id).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionSuccessMessage = "Data hewan berhasil dihapus"
                    )
                    loadAllHewan()
                    onSuccess()
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Gagal menghapus data hewan"
                    )
                }
            )
        }
    }

    fun updateSearchQuery(query: String) {
        val updated = filterList(_uiState.value.items, query)
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredItems = updated
        )
    }

    private fun filterList(source: List<HewanDto>, query: String): List<HewanDto> {
        if (query.isBlank()) return source
        val q = query.trim().lowercase()
        return source.filter {
            (it.nama ?: "").lowercase().contains(q) ||
                    (it.jenis ?: "").lowercase().contains(q) ||
                    (it.status ?: "").lowercase().contains(q)
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            actionSuccessMessage = null
        )
    }
}