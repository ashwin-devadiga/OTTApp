package com.example.ottapp.server.di

import com.example.ottapp.server.data.tmdb.TmdbCatalogRepository
import com.example.ottapp.server.data.tmdb.TmdbClient
import com.example.ottapp.server.data.tmdb.TmdbConfig
import com.example.ottapp.server.feature.home.GetHomeCatalogUseCase
import com.example.ottapp.server.feature.home.GetTitleDetailUseCase
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

fun serverModule(tmdbConfig: TmdbConfig) = module {
    single { tmdbConfig }
    single {
        HttpClient(CIO) {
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
    single { TmdbClient(httpClient = get(), config = get()) }
    single { TmdbCatalogRepository(tmdbClient = get(), config = get()) }
    factory { GetHomeCatalogUseCase(catalogRepository = get()) }
    factory { GetTitleDetailUseCase(catalogRepository = get()) }
}
