package com.example.ucp2.apiservice

import com.example.ucp2.repositori.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/** Menempelkan header Authorization, dan logout otomatis jika token ditolak. */
class AuthInterceptor(private val session: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val isAuthRoute = original.url.encodedPath.contains("/auth/")
        val token = session.token.value

        val request = if (!isAuthRoute && token != null) {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        } else original

        val response = chain.proceed(request)
        // 401 = token tidak ada, 403 = token tidak valid / kadaluarsa
        if (!isAuthRoute && (response.code == 401 || response.code == 403)) session.clear()
        return response
    }
}
