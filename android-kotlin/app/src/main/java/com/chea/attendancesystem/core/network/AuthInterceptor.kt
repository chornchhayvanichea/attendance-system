package com.chea.attendancesystem.core.network

import com.chea.attendancesystem.core.datastore.TokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStore: TokenStore,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenStore.tokenFlow.first() }
        val request =
            chain
                .request()
                .newBuilder()
                .apply {
                    if (token != null) header("Authorization", "Bearer $token")
                }.build()

        val response = chain.proceed(request)
        if (response.code == 401 && token != null) {
            runBlocking { tokenStore.clear() }
        }
        return response
    }
}
