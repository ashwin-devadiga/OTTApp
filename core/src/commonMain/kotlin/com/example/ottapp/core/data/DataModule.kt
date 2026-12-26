package com.example.ottapp.core.data

import com.example.ottapp.core.data.mapper.AuthSessionMapper
import com.example.ottapp.core.data.mapper.HomePageMapper
import com.example.ottapp.core.data.mapper.TitleDetailMapper
import com.example.ottapp.core.data.mapper.TitleMapper
import com.example.ottapp.core.domain.AuthRepository
import com.example.ottapp.core.domain.CatalogRepository
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

private const val HTTP_REQUEST_TIMEOUT_MS = 30_000L
private const val HTTP_CONNECT_TIMEOUT_MS = 15_000L
private const val HTTP_SOCKET_TIMEOUT_MS = 30_000L

val dataModule = module {
    single {
        HttpClient(platformHttpEngine()) {
            expectSuccess = false
            install(HttpTimeout) {
                requestTimeoutMillis = HTTP_REQUEST_TIMEOUT_MS
                connectTimeoutMillis = HTTP_CONNECT_TIMEOUT_MS
                socketTimeoutMillis = HTTP_SOCKET_TIMEOUT_MS
            }
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    },
                )
            }
        }
    }
    single<Settings> { Settings() }
    single { SessionSettingsStore(settings = get()) }
    factory { TitleMapper() }
    factory { HomePageMapper(titleMapper = get()) }
    factory { TitleDetailMapper(titleMapper = get()) }
    factory { AuthSessionMapper() }
    single { OttApiClient(httpClient = get()) }
    single<CatalogRepository> {
        CatalogRepositoryImpl(
            ottApiClient = get(),
            homePageMapper = get(),
            titleDetailMapper = get(),
        )
    }
    single<AuthRepository> {
        AuthRepositoryImpl(
            ottApiClient = get(),
            sessionStore = get(),
            authSessionMapper = get(),
        )
    }
}
