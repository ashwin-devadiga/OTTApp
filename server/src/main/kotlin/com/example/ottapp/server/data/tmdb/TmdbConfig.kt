package com.example.ottapp.server.data.tmdb

import io.ktor.server.application.Application

data class TmdbConfig(
    val baseUrl: String,
    /**
     * TMDB v4 auth token (`Authorization: Bearer <token>`).
     * Loaded from application.conf the same way as CMPDemo.
     */
    val bearerToken: String,
    val apiKey: String = "",
) {
    val isConfigured: Boolean
        get() = bearerToken.isNotBlank() || apiKey.isNotBlank()
}

private const val DEFAULT_BASE_URL = "https://api.themoviedb.org/3"

/**
 * Same idea as CMPDemo `loadTMDbConfig`: read `tmdb.*` from Ktor config.
 * Uses property paths so `testApplication` (empty MapApplicationConfig) does not crash.
 */
fun Application.loadTmdbConfig(): TmdbConfig {
    val root = environment.config

    val baseUrl = root.propertyOrNull("tmdb.baseUrl")?.getString()
        ?.takeIf { it.isNotBlank() }
        ?: DEFAULT_BASE_URL

    val bearerToken = root.propertyOrNull("tmdb.bearerToken")?.getString().orEmpty().trim()
        .ifBlank { System.getenv("TMDB_BEARER_TOKEN").orEmpty().trim() }
        .ifBlank { System.getenv("TMDB_API_KEY").orEmpty().trim() }

    val apiKey = root.propertyOrNull("tmdb.apiKey")?.getString().orEmpty().trim()
        .ifBlank { System.getenv("TMDB_API_KEY").orEmpty().trim() }
        .let { key ->
            if (key.isNotBlank() && key == bearerToken && bearerToken.startsWith("eyJ")) "" else key
        }

    return TmdbConfig(
        baseUrl = baseUrl,
        bearerToken = bearerToken,
        apiKey = apiKey,
    )
}
