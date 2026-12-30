package com.example.ottapp.core.common.di

import com.example.ottapp.core.domain.ClearSessionUseCase
import com.example.ottapp.core.domain.GetHomePageUseCase
import com.example.ottapp.core.domain.GetSessionUseCase
import com.example.ottapp.core.domain.GetTitleDetailUseCase
import com.example.ottapp.core.domain.LoginUseCase
import com.example.ottapp.core.domain.LogoutUseCase
import com.example.ottapp.core.domain.RegisterUseCase
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.qualifier.named
import org.koin.dsl.module

val coreModule = module {
    single<CoroutineDispatcher>(named(DispatcherNames.IO)) { AppDispatchers.IO }
    single<CoroutineDispatcher>(named(DispatcherNames.DEFAULT)) { AppDispatchers.Default }
    single<CoroutineDispatcher>(named(DispatcherNames.MAIN)) { AppDispatchers.Main }

    factory { GetHomePageUseCase(catalogRepository = get()) }
    factory { GetTitleDetailUseCase(catalogRepository = get()) }
    factory { RegisterUseCase(authRepository = get()) }
    factory { LoginUseCase(authRepository = get()) }
    factory { GetSessionUseCase(authRepository = get()) }
    factory { ClearSessionUseCase(authRepository = get()) }
    factory { LogoutUseCase(authRepository = get()) }
}
