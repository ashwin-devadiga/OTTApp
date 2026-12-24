package com.example.ottapp.server.data.tmdb

data class TmdbConfig(
    val apiKey: String,
    val baseUrl: String = DEFAULT_BASE_URL,
) {
    val isConfigured: Boolean get() = apiKey.isNotBlank()

    companion object {
        private const val DEFAULT_BASE_URL = "https://api.themoviedb.org/3"
        private const val ENV_API_KEY = "TMDB_API_KEY"

        fun fromEnvironment(): TmdbConfig =
            TmdbConfig(apiKey = System.getenv(ENV_API_KEY).orEmpty().trim())
    }
}
