package com.example.ucp2pam.data.remote.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("ternakku_prefs", Context.MODE_PRIVATE)

    private val _token = MutableStateFlow(prefs.getString(KEY_TOKEN, null))
    val token: StateFlow<String?> = _token

    fun getToken(): String? = _token.value

    fun getUsername(): String = prefs.getString(KEY_USERNAME, "") ?: ""

    fun save(token: String, username: String) {
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_USERNAME, username).apply()
        _token.value = token
    }

    fun clear() {
        prefs.edit().clear().apply()
        _token.value = null
    }

    private companion object {
        const val KEY_TOKEN = "jwt_token"
        const val KEY_USERNAME = "username"
    }
}