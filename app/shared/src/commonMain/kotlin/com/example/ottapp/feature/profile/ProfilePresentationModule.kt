package com.example.ottapp.feature.profile

import com.example.ottapp.core.common.di.DispatcherNames
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

val profilePresentationModule = module {
    factory { ProfileReducer() }
    factory {
        ProfileHandler(
            getSessionUseCase = get(),
            logoutUseCase = get(),
            ioDispatcher = get<CoroutineDispatcher>(named(DispatcherNames.IO)),
        )
    }
    viewModel {
        ProfileViewModel(
            reducer = get(),
            handler = get(),
        )
    }
}
