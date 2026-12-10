package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Katalog
import com.example.ternakku.data.model.KatalogRequest
import com.example.ternakku.data.remote.ApiService

class KatalogRepository(private val api: ApiService) {

    suspend fun list(search: String?): Result<List<Katalog>> =
        safeCall { api.getKatalog(search?.takeIf { it.isNotBlank() }) }
            .map { it.data.orEmpty() }

    suspend fun detail(id: Int): Result<Katalog> =
        safeCall { api.getDetail(id) }
            .mapCatching { it.data ?: error("Data tidak ditemukan") }

    suspend fun create(req: KatalogRequest): Result<Unit> =
        safeCall { api.create(req) }.map { }

    suspend fun update(id: Int, req: KatalogRequest): Result<Unit> =
        safeCall { api.update(id, req) }.map { }

    suspend fun delete(id: Int): Result<Unit> =
        safeCall { api.delete(id) }.map { }
}





