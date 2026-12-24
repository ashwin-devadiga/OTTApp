package com.example.ottapp.core.common.di

import com.example.ottapp.core.domain.GetHomeCatalogUseCase
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.qualifier.named
import org.koin.dsl.module

val coreModule = module {
    single<CoroutineDispatcher>(named(DispatcherNames.IO)) { AppDispatchers.IO }
    single<CoroutineDispatcher>(named(DispatcherNames.DEFAULT)) { AppDispatchers.Default }
    single<CoroutineDispatcher>(named(DispatcherNames.MAIN)) { AppDispatchers.Main }

    factory { GetHomeCatalogUseCase(catalogRepository = get()) }
}
