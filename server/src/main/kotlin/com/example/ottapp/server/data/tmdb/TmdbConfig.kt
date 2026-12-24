package com.example.ottapp.server.data.tmdb

import com.typesafe.config.ConfigFactory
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
private const val LOCAL_CONF_RESOURCE = "application.local.conf"

/**
 * Same idea as CMPDemo `loadTMDbConfig`: read `tmdb.*` from Ktor config.
 * Uses property paths so `testApplication` (empty MapApplicationConfig) does not crash.
 *
 * Optional [application.local.conf] is merged in Kotlin because the Typesafe Config
 * version shipped with Ktor does not support `include optional(...)`.
 */
fun Application.loadTmdbConfig(): TmdbConfig {
    val root = environment.config
    val local = loadLocalApplicationConfig()

    val baseUrl = localString(local, "tmdb.baseUrl")
        ?: root.propertyOrNull("tmdb.baseUrl")?.getString()?.takeIf { it.isNotBlank() }
        ?: DEFAULT_BASE_URL

    val bearerToken = localString(local, "tmdb.bearerToken")
        ?: root.propertyOrNull("tmdb.bearerToken")?.getString().orEmpty().trim()
            .ifBlank { System.getenv("TMDB_BEARER_TOKEN").orEmpty().trim() }
            .ifBlank { System.getenv("TMDB_API_KEY").orEmpty().trim() }

    val apiKey = localString(local, "tmdb.apiKey")
        ?: root.propertyOrNull("tmdb.apiKey")?.getString().orEmpty().trim()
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

private fun loadLocalApplicationConfig(): com.typesafe.config.Config {
    val resource = Thread.currentThread().contextClassLoader
        ?.getResource(LOCAL_CONF_RESOURCE)
        ?: TmdbConfig::class.java.classLoader?.getResource(LOCAL_CONF_RESOURCE)
        ?: return ConfigFactory.empty()
    return runCatching {
        ConfigFactory.parseURL(resource).resolve()
    }.getOrElse { ConfigFactory.empty() }
}

private fun localString(config: com.typesafe.config.Config, path: String): String? {
    if (!config.hasPath(path)) return null
    return config.getString(path).trim().takeIf { it.isNotBlank() }
}
