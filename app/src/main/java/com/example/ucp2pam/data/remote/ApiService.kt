package com.example.ucp2pam.data.remote

import retrofit2.http.*

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): BasicResponse

    @GET("hewan")
    suspend fun getHewan(): HewanListResponse

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanResponse

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): HewanResponse

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): HewanResponse

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): BasicResponse
}