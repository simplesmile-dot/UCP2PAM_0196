package com.example.ternakku.data.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserDto(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val role: String? = null
)

data class AuthResponse(
    val message: String? = null,
    val token: String? = null,
    val data: UserDto? = null
)