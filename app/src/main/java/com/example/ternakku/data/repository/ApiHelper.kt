package com.example.ternakku.data.repository

import com.google.gson.JsonParser
import retrofit2.Response

class UnauthorizedException(message: String) : Exception(message)

private fun <T> Response<T>.errorMessage(): String = try {
    val raw = errorBody()?.string().orEmpty()
    val obj = JsonParser.parseString(raw).asJsonObject
    obj.get("message")?.asString ?: obj.get("error")?.asString ?: "Error ${code()}"
} catch (e: Exception) {
    "Error ${code()}"
}

/** Membungkus pemanggilan Retrofit menjadi Result + pesan error yang rapi. */
suspend fun <T> safeCall(block: suspend () -> Response<T>): Result<T> = try {
    val r = block()
    when {
        r.isSuccessful && r.body() != null -> Result.success(r.body()!!)
        r.isSuccessful -> @Suppress("UNCHECKED_CAST") Result.success(Unit as T)
        r.code() == 401 || r.code() == 403 -> Result.failure(UnauthorizedException(r.errorMessage()))
        else -> Result.failure(Exception(r.errorMessage()))
    }
} catch (e: java.io.IOException) {
    Result.failure(Exception("Tidak dapat terhubung ke server. Periksa jaringan / BASE_URL."))
} catch (e: Exception) {
    Result.failure(e)
}


