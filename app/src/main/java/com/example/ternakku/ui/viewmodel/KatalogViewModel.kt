package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Katalog
import com.example.ternakku.data.model.KatalogRequest
import com.example.ternakku.data.repository.KatalogRepository
import com.example.ternakku.data.repository.UnauthorizedException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KatalogUiState(
    val loading: Boolean = false,
    val items: List<Katalog> = emptyList(),
    val query: String = "",
    val error: String? = null,
    val unauthorized: Boolean = false
)

class KatalogViewModel(private val repo: KatalogRepository) : ViewModel() {

    private val _state = MutableStateFlow(KatalogUiState())
    val state: StateFlow<KatalogUiState> = _state.asStateFlow()

    private val _detail = MutableStateFlow<Katalog?>(null)
    val detail: StateFlow<Katalog?> = _detail.asStateFlow()

    // Event sekali pakai: pesan snackbar dan sinyal "selesai" (navigasi kembali)
    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()
    private val _done = MutableSharedFlow<Unit>()
    val done: SharedFlow<Unit> = _done.asSharedFlow()

    private fun handleFail(e: Throwable) {
        if (e is UnauthorizedException) {
            _state.update { it.copy(unauthorized = true, loading = false) }
        } else {
            _state.update { it.copy(error = e.message ?: "Terjadi kesalahan", loading = false) }
        }
    }

    fun onQuery(q: String) {
        _state.update { it.copy(query = q) }
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, unauthorized = false) }
            repo.list(_state.value.query).fold(
                onSuccess = { list -> _state.update { it.copy(items = list, loading = false) } },
                onFailure = { handleFail(it) }
            )
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detail.value = null
            repo.detail(id).fold(
                onSuccess = { _detail.value = it },
                onFailure = { handleFail(it) }
            )
        }
    }

    fun save(id: Int?, req: KatalogRequest) {
        viewModelScope.launch {
            val res = if (id == null) repo.create(req) else repo.update(id, req)
            res.fold(
                onSuccess = {
                    _events.emit("Data berhasil disimpan")
                    _done.emit(Unit)
                },
                onFailure = {
                    if (it is UnauthorizedException) handleFail(it)
                    else _events.emit(it.message ?: "Gagal menyimpan")
                }
            )
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.delete(id).fold(
                onSuccess = {
                    _events.emit("Data dihapus")
                    _done.emit(Unit)
                },
                onFailure = {
                    if (it is UnauthorizedException) handleFail(it)
                    else _events.emit(it.message ?: "Gagal menghapus")
                }
            )
        }
    }

    fun reset() {
        _state.value = KatalogUiState()
        _detail.value = null
    }
}
