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
            parameter("page", 1)
        }.body()

    suspend fun getPopularMovies(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/movie/popular") {
            authorize()
            parameter("page", 1)
        }.body()

    suspend fun getPopularTv(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/tv/popular") {
            authorize()
            parameter("page", 1)
        }.body()

    suspend fun getTopRatedMovies(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/movie/top_rated") {
            authorize()
            parameter("page", 1)
        }.body()

    suspend fun getTopRatedTv(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/tv/top_rated") {
            authorize()
            parameter("page", 1)
        }.body()

    suspend fun getNowPlayingMovies(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/movie/now_playing") {
            authorize()
            parameter("page", 1)
        }.body()

    suspend fun getUpcomingMovies(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/movie/upcoming") {
            authorize()
            parameter("page", 1)
        }.body()

    suspend fun getOnTheAirTv(): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/tv/on_the_air") {
            authorize()
            parameter("page", 1)
        }.body()

    suspend fun getMovieDetail(id: Int): TmdbTitleDetailResponse =
        httpClient.get("${config.baseUrl}/movie/$id") {
            authorize()
        }.body()

    suspend fun getTvDetail(id: Int): TmdbTitleDetailResponse =
        httpClient.get("${config.baseUrl}/tv/$id") {
            authorize()
        }.body()

    suspend fun getMovieRecommendations(id: Int): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/movie/$id/recommendations") {
            authorize()
            parameter("page", 1)
        }.body()

    suspend fun getTvRecommendations(id: Int): TmdbPagedResponse =
        httpClient.get("${config.baseUrl}/tv/$id/recommendations") {
            authorize()
            parameter("page", 1)
        }.body()

    private fun io.ktor.client.request.HttpRequestBuilder.authorize() {
        if (config.bearerToken.isNotBlank()) {
            header(HttpHeaders.Authorization, "Bearer ${config.bearerToken}")
        }
        if (config.apiKey.isNotBlank()) {
            parameter("api_key", config.apiKey)
        }
    }
}
