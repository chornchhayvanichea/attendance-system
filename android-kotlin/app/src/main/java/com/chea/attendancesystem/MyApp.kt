package com.chea.attendancesystem

import android.app.Application
import com.chea.attendancesystem.core.network.networkModule
import com.chea.attendancesystem.core.network.storageModule
import com.chea.attendancesystem.feature.auth.authModule
import com.chea.attendancesystem.feature.classes.classModule
import com.chea.attendancesystem.feature.manage.manageModule
import com.chea.attendancesystem.feature.overview.overviewModule
import com.chea.attendancesystem.feature.reports.reportsModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

import androidx.compose.runtime.Composable

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyApp)
            modules(storageModule, networkModule, authModule, classModule, manageModule, overviewModule, reportsModule)
        }
    }
}

@Composable
fun hello(): Unit {

}
