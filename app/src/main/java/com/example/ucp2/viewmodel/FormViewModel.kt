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
import java.util.Date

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

    fun save() {
        val form = uiState
        val harga = form.harga.toIntOrNull()
        val hanyaHuruf = Regex("""[\p{L} ]+""")
        val formatNama = Regex("""(?=.*\p{L})[\p{L}0-9 ]+""")
        val hariIni = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val error = when {
            form.nama.isBlank() -> "Nama hewan wajib diisi"
            !formatNama.matches(form.nama.trim()) -> "Nama harus mengandung huruf dan tanpa simbol"
            form.jenis.isBlank() -> "Jenis wajib diisi"
            !hanyaHuruf.matches(form.jenis.trim()) -> "Jenis hanya boleh huruf"
            !isValidDate(form.tanggalLahir) -> "Tanggal lahir wajib dipilih"
            form.tanggalLahir != hariIni -> "Tanggal lahir tidak boleh melebihi hari ini"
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

            // Tolak nama yang sudah dipakai hewan lain
            when (val daftar = repository.getAll()) {
                is ApiResult.Error -> {
                    uiState = uiState.copy(loading = false, error = daftar.message)
                    return@launch
                }
                is ApiResult.Success -> if (daftar.data.any {
                        it.id != id && it.nama.trim().equals(request.nama, ignoreCase = true)
                    }) {
                    uiState = uiState.copy(loading = false, error = "Nama hewan sudah ada")
                    return@launch
                }
            }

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