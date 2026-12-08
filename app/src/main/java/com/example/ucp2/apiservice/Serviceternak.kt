package com.example.ucp2.apiservice

import com.example.ucp2.model.*
import retrofit2.http.*

interface ServiceApiTernak {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): MessageResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("hewan")
    suspend fun getAll(): ApiResponse<List<Hewan>>

    @GET("hewan/{id}")
    suspend fun getById(@Path("id") id: Int): ApiResponse<Hewan>

    @POST("hewan")
    suspend fun create(@Body body: HewanRequest): ApiResponse<Hewan>

    @PUT("hewan/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: HewanRequest): ApiResponse<Hewan>

    @DELETE("hewan/{id}")
    suspend fun delete(@Path("id") id: Int): MessageResponse
}