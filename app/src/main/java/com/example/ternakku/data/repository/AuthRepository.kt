package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.AuthResponse
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.TernakApiService
import retrofit2.Response

class AuthRepository(
    private val apiService: TernakApiService,
    private val tokenManager: TokenManager
) {
    suspend fun register(username: String, email: String, password: String): Result<AuthResponse> {
        return try {
            val response: Response<AuthResponse> = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                val msg = when (response.code()) {
                    400 -> body?.message ?: "Data registrasi tidak valid atau email sudah terdaftar"
                    else -> body?.message ?: "Gagal mendaftar (kode ${response.code()})"
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server"))
        }
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response: Response<AuthResponse> = apiService.login(
                LoginRequest(email = email.trim(), password = password)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val token = body.token
                if (!token.isNullOrBlank()) {
                    tokenManager.saveToken(token)
                    Result.success(body)
                } else {
                    Result.failure(IllegalStateException(body.message ?: "Token tidak ditemukan pada respons login"))
                }
            } else {
                val msg = when (response.code()) {
                    400, 401 -> body?.message ?: "Email atau password salah"
                    else -> body?.message ?: "Gagal login (kode ${response.code()})"
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server"))
        }
    }

    fun logout() {
        tokenManager.clearToken()
    }

    fun hasToken(): Boolean = !tokenManager.getToken().isNullOrBlank()
}