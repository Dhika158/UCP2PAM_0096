package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState

    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            repo.login(email, password)
                .onSuccess { _loginState.value = UiState.Success(Unit) }
                .onFailure { _loginState.value = UiState.Error(it.message ?: "Login gagal") }
        }
    }

    fun register(username: String, email: String, password: String) {
        when {
            username.isBlank() || email.isBlank() || password.isBlank() ->
                _registerState.value = UiState.Error("Semua field wajib diisi")
            username.length < 3 -> _registerState.value = UiState.Error("Username minimal 3 karakter")
            username.any { it.isWhitespace() } -> _registerState.value = UiState.Error("Username tidak boleh mengandung spasi")
            password.length < 8 -> _registerState.value = UiState.Error("Password minimal 8 karakter")
            else -> viewModelScope.launch {
                _registerState.value = UiState.Loading
                repo.register(username, email, password)
                    .onSuccess { _registerState.value = UiState.Success(it) }
                    .onFailure { _registerState.value = UiState.Error(it.message ?: "Registrasi gagal") }
            }
        }
    }

    fun resetStates() {
        _loginState.value = UiState.Idle
        _registerState.value = UiState.Idle
    }

    fun logout() {
        repo.logout()
        resetStates()
    }
}