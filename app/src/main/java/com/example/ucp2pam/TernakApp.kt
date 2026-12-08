package com.example.ucp2pam

import android.app.Application
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.remote.RetrofitClient
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.data.repository.HewanRepository
import com.example.ucp2pam.ui.viewmodel.ViewModelFactory

/** Container dependensi sederhana (tanpa Hilt) supaya setup cepat. */
class TernakApp : Application() {
    val tokenManager by lazy { TokenManager(this) }
    private val api by lazy { RetrofitClient.create(tokenManager) }
    val viewModelFactory by lazy {
        ViewModelFactory(AuthRepository(api, tokenManager), HewanRepository(api))
    }
}