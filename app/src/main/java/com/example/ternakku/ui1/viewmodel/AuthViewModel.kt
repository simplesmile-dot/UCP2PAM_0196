package com.example.ternakku.ui1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.UserDto
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val user: UserDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isLoggedIn = authRepository.hasToken())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Username, email, dan password wajib diisi"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                isRegisterSuccess = false
            )
            val result = authRepository.register(username, email, password)
            result.fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRegisterSuccess = true,
                        successMessage = response.message ?: "Registrasi berhasil, silakan login"
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRegisterSuccess = false,
                        errorMessage = throwable.message ?: "Registrasi gagal"
                    )
                }
            )
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Email dan password wajib diisi"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = authRepository.login(email, password)
            result.fold(
                onSuccess = { authResponse ->
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isLoggedIn = true,
                        user = authResponse.data,
                        errorMessage = null
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = false,
                        errorMessage = throwable.message ?: "Login gagal"
                    )
                }
            )
        }
    }

    fun resetRegisterState() {
        _uiState.value = _uiState.value.copy(
            isRegisterSuccess = false,
            errorMessage = null
        )
    }

    fun onUnauthorized() {
        authRepository.logout()
        _uiState.value = AuthUiState(
            isLoading = false,
            isLoggedIn = false,
            user = null,
            errorMessage = "Sesi berakhir, silakan login ulang"
        )
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState(
            isLoading = false,
            isLoggedIn = false,
            user = null,
            errorMessage = null
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}