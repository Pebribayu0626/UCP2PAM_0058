package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// SESUAIKAN: nama field login (username / email) mengikuti backend
data class LoginRequest(val username: String, val password: String)

// SESUAIKAN: letak token bisa di data.token, token, atau accessToken
data class LoginResponse(
    val message: String? = null,
    val token: String? = null
)

// SESUAIKAN: nama dan tipe field mengikuti model Sequelize Katalog
data class Katalog(
    val id: Int = 0,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("jenis") val jenis: String = "",
    @SerializedName("umur") val umur: Int = 0,
    @SerializedName("harga") val harga: Double = 0.0,
    @SerializedName("deskripsi") val deskripsi: String? = null
)

data class KatalogRequest(
    val nama: String,
    val jenis: String,
    val umur: Int,
    val harga: Double,
    val deskripsi: String?
)

// SESUAIKAN: kalau backend membungkus {message, data}, pakai wrapper ini.
// Kalau response berupa array/objek langsung, hapus wrapper di ApiService.
data class ApiResponse<T>(val message: String? = null, val data: T? = null)



