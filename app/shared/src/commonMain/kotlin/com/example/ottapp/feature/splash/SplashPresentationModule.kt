package com.example.ottapp.feature.splash

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val splashPresentationModule = module {
    factory { SplashReducer() }
    viewModel {
        SplashViewModel(
            reducer = get(),
            getSessionUseCase = get(),
        )
    }
}
