package com.chea.attendancesystem.feature.auth

import com.chea.attendancesystem.core.datastore.TokenStore

class AuthRepository(
    private val api: AuthApi,
    private val tokenStore: TokenStore
) {
    suspend fun login(loginRequest: LoginRequest) {
        tokenStore.save(api.login(loginRequest).token)
    }

    suspend fun register(registerRequest: RegisterRequest) {
        api.register(registerRequest)
        login(LoginRequest(login = registerRequest.email, password = registerRequest.password))
    }

    suspend fun logout() {
        tokenStore.clear()
    }
}
