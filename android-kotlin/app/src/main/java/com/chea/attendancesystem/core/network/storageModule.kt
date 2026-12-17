package com.chea.attendancesystem.core.network

import com.chea.attendancesystem.core.datastore.TokenStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val storageModule =
    module {
        single { TokenStore(androidContext()) }
    }
