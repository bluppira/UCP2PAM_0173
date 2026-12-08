package com.example.ucp2.repositori

import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val message: String) : ApiResult<Nothing>
}

suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    ApiResult.Error(parseError(e))
} catch (e: IOException) {
    ApiResult.Error("Tidak bisa terhubung ke server")
} catch (e: Exception) {
    ApiResult.Error("Terjadi kesalahan: ${e.message}")
}

/** Backend mengirim {message} atau, untuk validasi, {errors:[{msg}]}. */
private fun parseError(e: HttpException): String = try {
    val json = JSONObject(e.response()?.errorBody()?.string().orEmpty())
    val errors = json.optJSONArray("errors")
    if (errors != null) {
        (0 until errors.length()).joinToString("\n") { errors.getJSONObject(it).getString("msg") }
    } else json.getString("message")
} catch (_: Exception) {
    "Permintaan gagal (kode ${e.code()})"
}