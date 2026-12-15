package com.chea.attendancesystem.feature.auth

import android.util.Base64
import com.chea.attendancesystem.core.datastore.TokenStore
import kotlinx.coroutines.flow.first
import org.json.JSONObject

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

    suspend fun currentRole(): String? {
        val payload = tokenStore.tokenFlow.first()?.split(".")?.getOrNull(1) ?: return null
        return runCatching {
            val json = String(Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP))
            JSONObject(json).optString("role").ifBlank { null }
        }.getOrNull()
    }

    suspend fun logout() {
        tokenStore.clear()
    }
}
