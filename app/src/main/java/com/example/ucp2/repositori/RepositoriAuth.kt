package com.example.ucp2.repositori

import com.example.ucp2.apiservice.ServiceApiTernak
import com.example.ucp2.model.LoginRequest
import com.example.ucp2.model.RegisterRequest

class RepositoriAuth(private val api: ServiceApiTernak, private val session: SessionManager) {
    suspend fun login(email: String, password: String) = safeCall {
        val result = api.login(LoginRequest(normalizeEmail(email), password))
        session.save(result.token)
    }

    suspend fun register(username: String, email: String, password: String) = safeCall {
        api.register(RegisterRequest(username.trim(), email.trim(), password))
    }

    fun logout() = session.clear()

    /**
     * Backend menormalisasi email saat register (normalizeEmail) tetapi tidak saat login,
     * jadi aturan yang sama diterapkan di sini.
     */
    private fun normalizeEmail(raw: String): String {
        val email = raw.trim().lowercase()
        val local = email.substringBeforeLast('@')
        val domain = email.substringAfterLast('@', "")
        if (domain != "gmail.com" && domain != "googlemail.com") return email
        return local.substringBefore('+').replace(".", "") + "@gmail.com"
    }
}