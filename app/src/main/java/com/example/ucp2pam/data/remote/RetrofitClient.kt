package com.example.ucp2pam.data.remote

import com.example.ternakku.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Emulator Android -> localhost laptop = 10.0.2.2
    // HP fisik: ganti dengan IP laptop, mis. "http://192.168.1.10:3000/api/v1/"
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    fun create(tokenManager: TokenManager): ApiService {
        val authInterceptor = Interceptor { chain ->
            val builder = chain.request().newBuilder()
            tokenManager.getToken()?.let { builder.addHeader("Authorization", "Bearer $it") }
            val response = chain.proceed(builder.build())

            // Token kadaluarsa/tidak valid (backend membalas 401/403) -> paksa logout.
            val isAuthEndpoint = chain.request().url.encodedPath.contains("/auth/")
            if (!isAuthEndpoint && (response.code == 401 || response.code == 403)) {
                tokenManager.clear()
            }
            response
        }

        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}