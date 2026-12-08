package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ucp2.model.Hewan
import com.example.ucp2.repositori.ApiResult
import com.example.ucp2.repositori.RepositoriAuth
import com.example.ucp2.repositori.RepositoriHewan
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class ListUiState(
    val loading: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val query: String = "",
    val error: String? = null
) {
    // Search: filter di sisi aplikasi karena backend tidak punya endpoint pencarian
    val filtered: List<Hewan>
        get() = items.filter {
            it.nama.contains(query.trim(), ignoreCase = true) ||
                    it.jenis.contains(query.trim(), ignoreCase = true)
        }
}

class HomeViewModel(
    private val repository: RepositoriHewan,
    private val repositoriAuth: RepositoriAuth
) : ViewModel() {
    var uiState by mutableStateOf(ListUiState())
        private set

    fun load() {
        viewModelScope.launch {
            uiState = uiState.copy(loading = true, error = null)
            when (val result = repository.getAll()) {
                is ApiResult.Success -> uiState = uiState.copy(loading = false, items = result.data)
                is ApiResult.Error -> uiState = uiState.copy(loading = false, error = result.message)
            }
        }
    }

    fun search(query: String) {
        uiState = uiState.copy(query = query)
    }

    fun logout() = repositoriAuth.logout()
}