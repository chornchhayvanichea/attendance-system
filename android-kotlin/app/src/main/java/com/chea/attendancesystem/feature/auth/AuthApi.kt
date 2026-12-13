package com.chea.attendancesystem.feature.auth

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): UserResponse   // what does register return?

    @GET("auth/me")
    suspend fun me(): UserResponse   // if you have a "current user" endpoint
}
