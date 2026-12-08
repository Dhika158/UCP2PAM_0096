package com.example.ucp2pam

import android.app.Application
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.viewmodel.ViewModelFactory

/** Container dependensi sederhana (tanpa Hilt) supaya setup cepat. */
class TernakApp : Application() {
    val tokenManager by lazy { TokenManager(this) }
    private val api by lazy { RetrofitClient.create(tokenManager) }
    val viewModelFactory by lazy {
        ViewModelFactory(AuthRepository(api, tokenManager), HewanRepository(api))
    }
}