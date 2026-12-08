package com.example.ucp2.repositori

import com.example.ucp2.apiservice.ServiceApiTernak
import com.example.ucp2.model.HewanRequest

class RepositoriHewan(private val api: ServiceApiTernak) {
    suspend fun getAll() = safeCall { api.getAll().data }
    suspend fun getById(id: Int) = safeCall { api.getById(id).data }
    suspend fun create(request: HewanRequest) = safeCall { api.create(request).data }
    suspend fun update(id: Int, request: HewanRequest) = safeCall { api.update(id, request).data }
    suspend fun delete(id: Int) = safeCall { api.delete(id) }
}