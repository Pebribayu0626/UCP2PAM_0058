package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore("session")

class TokenStore(private val context: Context) {
    private val key = stringPreferencesKey("jwt")

    val tokenFlow: Flow<String?> = context.sessionDataStore.data.map { it[key] }

    suspend fun token(): String? = tokenFlow.first()
    suspend fun save(token: String) { context.sessionDataStore.edit { it[key] = token } }
    suspend fun clear() { context.sessionDataStore.edit { it.remove(key) } }
}

