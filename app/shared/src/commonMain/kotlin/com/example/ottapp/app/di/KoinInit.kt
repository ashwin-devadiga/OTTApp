package com.example.ottapp.app.di

import com.example.ottapp.core.common.di.coreModule
import com.example.ottapp.core.data.dataModule
import com.example.ottapp.feature.detail.detailPresentationModule
import com.example.ottapp.feature.home.homePresentationModule
import com.example.ottapp.feature.login.loginPresentationModule
import com.example.ottapp.feature.profile.profilePresentationModule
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
            dataModule,
            splashPresentationModule,
            loginPresentationModule,
            homePresentationModule,
            detailPresentationModule,
            profilePresentationModule,
        )
        modules(platformModules)
    }
}
