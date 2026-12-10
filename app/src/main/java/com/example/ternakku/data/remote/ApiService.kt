package com.example.ternakku.data.remote

import com.example.ternakku.data.model.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // SESUAIKAN semua path dengan Postman (bisa "auth/login", "katalog", dll.)
    @POST("login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("katalog")
    suspend fun getKatalog(@Query("search") search: String? = null): Response<ApiResponse<List<Katalog>>>

    @GET("katalog/{id}")
    suspend fun getDetail(@Path("id") id: Int): Response<ApiResponse<Katalog>>

    @POST("katalog")
    suspend fun create(@Body body: KatalogRequest): Response<ResponseBody>

    @PUT("katalog/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: KatalogRequest): Response<ResponseBody>

    @DELETE("katalog/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ResponseBody>
}
