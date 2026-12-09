package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ucp2.repositori.ApiResult
import com.example.ucp2.repositori.RepositoriAuth
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val registered: Boolean = false
)

class AuthViewModel(private val repository: RepositoriAuth) : ViewModel() {
    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            uiState = AuthUiState(loading = true)
            val result = repository.login(email, password)
            // Jika sukses, token tersimpan dan navigasi berpindah otomatis
            uiState = AuthUiState(error = (result as? ApiResult.Error)?.message)
        }
    }

    fun register(username: String, email: String, password: String) {
        val hurufAngka = Regex("[A-Za-z0-9]+")
        val formatGmail = Regex("[A-Za-z0-9]+@gmail\\.com", RegexOption.IGNORE_CASE)
        val error = when {
            username.isBlank() || email.isBlank() || password.isBlank() -> "Semua kolom wajib diisi"
            !hurufAngka.matches(username.trim()) -> "Username hanya boleh huruf dan angka"
            username.trim().length < 3 -> "Username minimal 3 karakter"
            !formatGmail.matches(email.trim()) -> "Email harus @gmail.com tanpa simbol"
            !hurufAngka.matches(password) -> "Password hanya boleh huruf dan angka"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (error != null) {
            uiState = AuthUiState(error = error)
            return
        }
        viewModelScope.launch {
            uiState = AuthUiState(loading = true)
            uiState = when (val result = repository.register(username, email, password)) {
                is ApiResult.Success -> AuthUiState(registered = true)
                is ApiResult.Error -> AuthUiState(error = result.message)
            }
        }
    }
}