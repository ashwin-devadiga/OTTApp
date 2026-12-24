package com.example.ottapp.feature.home

import com.example.ottapp.core.common.di.DispatcherNames
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

val homePresentationModule = module {
    factory { HomeReducer() }
    factory {
        HomeCatalogHandler(
            getHomeCatalogUseCase = get(),
            ioDispatcher = get<CoroutineDispatcher>(named(DispatcherNames.IO)),
        )
    }
    viewModel {
        HomeViewModel(
            reducer = get(),
            catalogHandler = get(),
        )
    }
}
