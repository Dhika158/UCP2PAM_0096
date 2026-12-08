package com.example.ucp2pam.data.repository

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** Membungkus pemanggilan API menjadi Result dengan pesan error yang ramah. */
suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    Result.failure(Exception(parseHttpError(e)))
} catch (e: IOException) {
    Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi & BASE_URL."))
} catch (e: Exception) {
    Result.failure(Exception(e.message ?: "Terjadi kesalahan tak terduga"))
}

private fun parseHttpError(e: HttpException): String {
    val fallback = when (e.code()) {
        401, 403 -> "Sesi berakhir, silakan login kembali"
        404 -> "Data tidak ditemukan"
        500 -> "Terjadi kesalahan pada server"
        else -> "Terjadi kesalahan (kode ${e.code()})"
    }
    return runCatching {
        val body = e.response()?.errorBody()?.string().orEmpty()
        val json = JsonParser.parseString(body).asJsonObject
        // Format backend: {message} atau {errors:[{msg}]} dari express-validator
        json.get("message")?.asString
            ?: json.getAsJsonArray("errors")?.firstOrNull()?.asJsonObject?.get("msg")?.asString
            ?: fallback
    }.getOrDefault(fallback)
}