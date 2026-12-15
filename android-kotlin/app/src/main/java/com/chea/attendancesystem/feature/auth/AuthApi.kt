package com.chea.attendancesystem.feature.auth

import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("register")
    suspend fun register(@Body body: RegisterRequest): UserResponse
}
