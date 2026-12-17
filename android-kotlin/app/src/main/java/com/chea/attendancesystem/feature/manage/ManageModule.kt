package com.chea.attendancesystem.feature.manage

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val manageModule = module {
    viewModelOf(::ManageViewModel)
}
