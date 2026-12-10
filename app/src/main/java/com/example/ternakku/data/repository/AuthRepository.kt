package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.remote.ApiService

class AuthRepository(private val api: ApiService, private val store: TokenStore) {

    suspend fun login(username: String, password: String): Result<Unit> {
        val res = safeCall { api.login(LoginRequest(username, password)) }
        return res.fold(
            onSuccess = {
                val token = it.token
                if (token.isNullOrBlank()) Result.failure(Exception("Token tidak ditemukan di response"))
                else {
                    store.save(token)
                    Result.success(Unit)
                }
            },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun logout() = store.clear()

    suspend fun hasToken() = !store.token().isNullOrBlank()
}

