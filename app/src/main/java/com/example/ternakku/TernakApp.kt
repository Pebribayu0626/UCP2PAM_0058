package com.example.ternakku

import android.app.Application
import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.KatalogRepository

class TernakApp : Application() {
    lateinit var authRepo: AuthRepository
    lateinit var katalogRepo: KatalogRepository

    override fun onCreate() {
        super.onCreate()
        val store = TokenStore(this)
        val api = RetrofitClient.create(store)
        authRepo = AuthRepository(api, store)
        katalogRepo = KatalogRepository(api)
    }
}

