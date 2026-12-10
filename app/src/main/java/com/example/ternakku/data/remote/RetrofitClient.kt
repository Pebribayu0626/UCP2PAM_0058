package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // SESUAIKAN: emulator = 10.0.2.2, HP fisik = IP LAN laptop. Harus diakhiri "/"
    const val BASE_URL = "http://10.0.2.2:3000/api/"

    fun create(tokenStore: TokenStore): ApiService {
        // Interceptor JWT: menempelkan Authorization: Bearer <token> di setiap request
        val authInterceptor = Interceptor { chain ->
            val token = runBlocking { tokenStore.token() }
            val request = chain.request().newBuilder().apply {
                if (!token.isNullOrBlank()) addHeader("Authorization", "Bearer $token")
            }.build()
            chain.proceed(request)
        }
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}


