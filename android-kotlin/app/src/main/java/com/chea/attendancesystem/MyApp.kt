package com.chea.attendancesystem

import com.chea.attendancesystem.core.network.networkModule
import com.chea.attendancesystem.core.network.storageModule
import com.chea.attendancesystem.feature.auth.authModule


import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyApp)
            modules(storageModule, networkModule, authModule)
        }
    }
}