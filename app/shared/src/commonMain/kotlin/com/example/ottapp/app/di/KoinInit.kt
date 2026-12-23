package com.example.ottapp.app.di

import com.example.ottapp.core.common.di.coreModule
import com.example.ottapp.feature.splash.splashPresentationModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

fun initKoin(
    platformModules: List<Module> = emptyList(),
    appDeclaration: KoinAppDeclaration = {},
) {
    startKoin {
        appDeclaration()
        modules(
            coreModule,
            splashPresentationModule,
        )
        modules(platformModules)
    }
}
