package com.example.ottapp.feature.login

import com.example.ottapp.core.common.di.DispatcherNames
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

val loginPresentationModule = module {
    factory { LoginReducer() }
    factory {
        LoginAuthHandler(
            loginUseCase = get(),
            registerUseCase = get(),
            ioDispatcher = get<CoroutineDispatcher>(named(DispatcherNames.IO)),
        )
    }
    viewModel {
        LoginViewModel(
            reducer = get(),
            authHandler = get(),
        )
    }
}
