@file:OptIn(InternalSerializationApi::class)

package com.example.ucp2.model

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable
@Serializable
data class LoginRequest(val email: String, val password: String)
@Serializable
data class RegisterRequest(val username: String, val email: String, val password: String)

@Serializable
data class User(val id: String, val username: String)
@Serializable
data class LoginResponse(val message: String, val token: String, val user: User)
@Serializable
data class MessageResponse(val message: String)

// Nama field harus sama dengan model Sequelize di backend
@Serializable
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Int,
    val status: String
)

@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String,
    val harga: Int,
    val status: String
)

@Serializable
data class ApiResponse<T>(val success: Boolean, val message: String, val data: T)