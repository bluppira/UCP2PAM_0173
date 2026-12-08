package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import com.example.ucp2.model.Hewan
import com.example.ucp2.repositori.ApiResult
import com.example.ucp2.repositori.RepositoriHewan
import com.example.ucp2.uicontroller.route.DestinasiDetail
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class DetailUiState(
    val loading: Boolean = true,
    val hewan: Hewan? = null,
    val error: String? = null,
    val deleted: Boolean = false
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoriHewan
) : ViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])
    var uiState by mutableStateOf(DetailUiState())
        private set

    fun load() {
        viewModelScope.launch {
            uiState = uiState.copy(loading = true, error = null)
            when (val result = repository.getById(id)) {
                is ApiResult.Success -> uiState = uiState.copy(loading = false, hewan = result.data)
                is ApiResult.Error -> uiState = uiState.copy(loading = false, error = result.message)
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            uiState = uiState.copy(loading = true, error = null)
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> uiState = uiState.copy(loading = false, deleted = true)
                is ApiResult.Error -> uiState = uiState.copy(loading = false, error = result.message)
            }
        }
    }
}