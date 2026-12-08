package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.data.remote.LoginRequest
import com.example.ucp2pam.data.remote.RegisterRequest

class AuthRepository(private val api: ApiService, private val tokens: TokenManager) {

    suspend fun login(email: String, password: String): Result<Unit> =
        safeCall { api.login(LoginRequest(email.trim(), password)) }
            .map { tokens.save(it.token, it.user.username) }

    suspend fun register(username: String, email: String, password: String): Result<String> =
        safeCall { api.register(RegisterRequest(username.trim(), email.trim(), password)) }
            .map { it.message ?: "Registrasi berhasil" }

    fun logout() = tokens.clear()
}