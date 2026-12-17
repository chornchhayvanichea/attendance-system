package com.chea.attendancesystem.core.network

import com.chea.attendancesystem.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val networkModule =
    module {
        single {
            OkHttpClient
                .Builder()
                .addInterceptor(AuthInterceptor(get()))
                .addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level =
                            if (BuildConfig.DEBUG) {
                                HttpLoggingInterceptor.Level.BODY
                            } else {
                                HttpLoggingInterceptor.Level.NONE
                            }
                        redactHeader("Authorization")
                    },
                ).build()
        }
        single {
            Retrofit
                .Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .client(get())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
    }
