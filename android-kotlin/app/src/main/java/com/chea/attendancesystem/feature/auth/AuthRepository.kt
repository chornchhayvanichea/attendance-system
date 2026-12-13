package com.chea.attendancesystem.feature.auth

import android.util.Log
import com.chea.attendancesystem.core.datastore.TokenStore


class AuthRepository (
    private val api: AuthApi,
    private val tokenStore: TokenStore
) {
    suspend fun login(loginRequest: LoginRequest) {
        val res = api.login(loginRequest)
        tokenStore.save(res.token)
    }
    suspend fun register(registerRequest: RegisterRequest) {
        val res = api.register(registerRequest)
        login(LoginRequest(registerRequest.email,registerRequest.password))
    }
    suspend fun logout() {
        tokenStore.clear()
    }
}