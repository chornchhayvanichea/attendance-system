package com.chea.attendancesystem.feature.classes

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit

val classModule = module {
    single { get<Retrofit>().create(ClassApi::class.java) }
    singleOf(::ClassRepository)
    viewModelOf(::ClassesViewModel)
    viewModelOf(::MarkAttendanceViewModel)
}

