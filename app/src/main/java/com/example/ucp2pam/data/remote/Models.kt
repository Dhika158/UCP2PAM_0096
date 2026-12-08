package com.example.ucp2pam.data.remote

import com.google.gson.annotations.SerializedName

// ---------- Auth ----------
data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val username: String, val email: String, val password: String)
data class UserDto(val id: String, val username: String)
data class LoginResponse(val message: String?, val token: String, val user: UserDto)
data class BasicResponse(val message: String?, val success: Boolean? = null)

// ---------- Hewan (Katalog) ----------
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val harga: Int,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val status: String
)

data class HewanListResponse(val success: Boolean, val message: String?, val data: List<Hewan>)
data class HewanResponse(val success: Boolean, val message: String?, val data: Hewan)