package com.chea.attendancesystem.feature.auth

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit

val authModule = module {
    single { get<Retrofit>().create(AuthApi::class.java) }
    singleOf(::AuthRepository)
    viewModelOf(::AuthViewModel)
}
