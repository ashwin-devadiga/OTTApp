package com.example.ottapp.feature.profile

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val profilePresentationModule = module {
    factory { ProfileReducer() }
    factory {
        ProfileHandler(
            getSessionUseCase = get(),
            clearSessionUseCase = get(),
        )
    }
    viewModel {
        ProfileViewModel(
            reducer = get(),
            handler = get(),
        )
    }
}
