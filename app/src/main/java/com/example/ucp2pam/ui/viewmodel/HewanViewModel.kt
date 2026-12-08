package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.data.remote.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HewanViewModel(private val repo: HewanRepository) : ViewModel() {

    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Loading)
    val listState: StateFlow<UiState<List<Hewan>>> = _listState

    // Search (S pada CRUDS): query + filter sisi client
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query
    fun onQueryChange(q: String) { _query.value = q }

    val filtered: StateFlow<UiState<List<Hewan>>> =
        combine(_listState, _query) { state, q ->
            if (state is UiState.Success && q.isNotBlank()) {
                val key = q.trim().lowercase()
                UiState.Success(state.data.filter {
                    it.nama.lowercase().contains(key) ||
                            it.jenis.lowercase().contains(key) ||
                            it.status.lowercase().contains(key)
                })
            } else state
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    private val _detail = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detail: StateFlow<UiState<Hewan>> = _detail

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving

    // Pesan sekali tampil (snackbar)
    private val _message = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val message: SharedFlow<String> = _message

    fun loadAll() {
        viewModelScope.launch {
            _listState.value = UiState.Loading
            repo.getAll()
                .onSuccess { _listState.value = UiState.Success(it) }
                .onFailure { _listState.value = UiState.Error(it.message ?: "Gagal memuat data") }
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detail.value = UiState.Loading
            repo.getById(id)
                .onSuccess { _detail.value = UiState.Success(it) }
                .onFailure { _detail.value = UiState.Error(it.message ?: "Gagal memuat detail") }
        }
    }

    fun clearDetail() { _detail.value = UiState.Idle }

    /** id == null -> create, selain itu update. onSuccess dipanggil di main thread. */
    fun save(id: Int?, req: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _saving.value = true
            val result = if (id == null) repo.create(req) else repo.update(id, req)
            _saving.value = false
            result
                .onSuccess {
                    _message.tryEmit(if (id == null) "Data berhasil ditambahkan" else "Data berhasil diperbarui")
                    loadAll()
                    onSuccess()
                }
                .onFailure { _message.tryEmit(it.message ?: "Gagal menyimpan data") }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.delete(id)
                .onSuccess { _message.tryEmit(it); loadAll() }
                .onFailure { _message.tryEmit(it.message ?: "Gagal menghapus data") }
        }
    }
}