package com.chea.attendancesystem.feature.auth// AuthModels.kt
import com.google.gson.annotations.SerializedName

// Requests
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    @SerializedName("full_name") val fullName: String
)

data class LoginRequest(
    val email: String,      // username OR email, depending on your backend
    val password: String
)

// Responses
data class TokenResponse(
    val token: String
)

data class UserResponse(
    val id: String,
    val username: String,
    val email: String,
    @SerializedName("full_name") val fullName: String,
    val role: String
)