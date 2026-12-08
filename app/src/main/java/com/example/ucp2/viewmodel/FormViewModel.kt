package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ucp2.model.HewanRequest
import com.example.ucp2.repositori.ApiResult
import com.example.ucp2.repositori.RepositoriHewan
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

data class FormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val loading: Boolean = false,
    val loadFailed: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

/** Dipakai bersama oleh EntryViewModel (id = null) dan EditViewModel. */
abstract class FormViewModel(
    private val repository: RepositoriHewan,
    private val id: Int?
) : ViewModel() {
    var uiState by mutableStateOf(FormUiState())
        private set

    init {
        if (id != null) load(id)
    }

    private fun load(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(loading = true)
            when (val result = repository.getById(id)) {
                is ApiResult.Success -> uiState = result.data.let {
                    FormUiState(it.nama, it.jenis, it.tanggal_lahir.orEmpty(), it.harga.toString(), it.status)
                }
                is ApiResult.Error -> uiState =
                    uiState.copy(loading = false, loadFailed = true, error = result.message)
            }
        }
    }

    fun onChange(newState: FormUiState) {
        uiState = newState.copy(error = null)
    }

    // Validasi di aplikasi, karena route hewan di backend belum memakai validator
    fun save() {
        val form = uiState
        val harga = form.harga.toIntOrNull()
        val error = when {
            form.nama.isBlank() -> "Nama hewan wajib diisi"
            form.jenis.isBlank() -> "Jenis wajib diisi"
            !isValidDate(form.tanggalLahir) -> "Format tanggal salah (YYYY-MM-DD)"
            harga == null || harga <= 0 -> "Harga harus angka lebih dari 0"
            else -> null
        }
        if (error != null || harga == null) {
            uiState = uiState.copy(error = error)
            return
        }

        val request = HewanRequest(
            form.nama.trim(), form.jenis.trim(), form.tanggalLahir, harga, form.status
        )
        viewModelScope.launch {
            uiState = uiState.copy(loading = true, error = null)
            val result = if (id == null) repository.create(request) else repository.update(id, request)
            when (result) {
                is ApiResult.Success -> uiState = uiState.copy(loading = false, saved = true)
                is ApiResult.Error -> uiState = uiState.copy(loading = false, error = result.message)
            }
        }
    }

    private fun isValidDate(value: String): Boolean {
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(value)) return false
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        return format.parse(value, ParsePosition(0)) != null
    }
}