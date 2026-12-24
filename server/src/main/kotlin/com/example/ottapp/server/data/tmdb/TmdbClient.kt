package com.example.ottapp.server.data.tmdb

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders

class TmdbClient(
    private val httpClient: HttpClient,
    private val config: TmdbConfig,
) {
    suspend fun getConfiguration(): TmdbConfigurationResponse =
        httpClient.get("${config.baseUrl}/configuration") {
            authorize()
        }.body()

    suspend fun getTrendingAllDay(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/trending/all/day") {
            authorize()
        }.body()

    suspend fun getPopularMovies(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/movie/popular") {
            authorize()
        }.body()

    suspend fun getPopularTv(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/tv/popular") {
            authorize()
        }.body()

    private fun io.ktor.client.request.HttpRequestBuilder.authorize() {
        // Prefer v4 read token as Bearer; also send v3 api_key for keys that only work as query.
        header(HttpHeaders.Authorization, "Bearer ${config.apiKey}")
        parameter("api_key", config.apiKey)
    }
}
