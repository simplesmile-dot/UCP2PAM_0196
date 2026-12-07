package com.example.ternakku.data.repository

import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.TernakApiService
import retrofit2.Response

class HewanRepository(private val apiService: TernakApiService) {

    suspend fun getAllHewan(): Result<List<HewanDto>> {
        return safeCall { apiService.getAllHewan() }.mapCatching { it.data ?: emptyList() }
    }

    suspend fun getHewanById(id: String): Result<HewanDto> {
        return safeCall { apiService.getHewanById(id) }.mapCatching {
            it.data ?: throw IllegalStateException(it.message ?: "Data hewan tidak ditemukan")
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<HewanDto> {
        return safeCall { apiService.createHewan(request) }.mapCatching {
            it.data ?: throw IllegalStateException(it.message ?: "Gagal menambah data hewan")
        }
    }

    suspend fun updateHewan(id: String, request: HewanRequest): Result<HewanDto> {
        return safeCall { apiService.updateHewan(id, request) }.mapCatching {
            it.data ?: throw IllegalStateException(it.message ?: "Gagal memperbarui data hewan")
        }
    }

    suspend fun deleteHewan(id: String): Result<Unit> {
        return safeCall { apiService.deleteHewan(id) }.map { }
    }

    private suspend fun <T> safeCall(call: suspend () -> Response<T>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) Result.success(body)
                else Result.failure(IllegalStateException("Respons server kosong"))
            } else {
                val errorMsg = when (response.code()) {
                    400 -> "Input data tidak valid (400)"
                    401 -> "Sesi berakhir atau tidak terautentikasi (401)"
                    403 -> "Akses ditolak (403)"
                    404 -> "Data tidak ditemukan (404)"
                    else -> "Kesalahan server (kode ${response.code()})"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server"))
        }
    }
}