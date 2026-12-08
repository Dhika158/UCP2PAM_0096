package com.example.ucp2pam.data.repository

import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.data.remote.HewanRequest

class HewanRepository(private val api: ApiService) {
    suspend fun getAll(): Result<List<Hewan>> = safeCall { api.getHewan().data }
    suspend fun getById(id: Int): Result<Hewan> = safeCall { api.getHewanById(id).data }
    suspend fun create(req: HewanRequest): Result<Hewan> = safeCall { api.createHewan(req).data }
    suspend fun update(id: Int, req: HewanRequest): Result<Hewan> = safeCall { api.updateHewan(id, req).data }
    suspend fun delete(id: Int): Result<String> =
        safeCall { api.deleteHewan(id) }.map { it.message ?: "Data berhasil dihapus" }
}