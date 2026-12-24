package com.example.ottapp.server.data.tmdb

import com.example.ottapp.server.feature.home.HomeResponse
import com.example.ottapp.server.feature.home.MediaTypeDto
import com.example.ottapp.server.feature.home.TitleDto

class TmdbCatalogRepository(
    private val tmdbClient: TmdbClient,
    private val config: TmdbConfig,
) {
    @Volatile
    private var imageBaseUrl: String? = null

    suspend fun getHomeCatalog(): HomeResponse {
        if (!config.isConfigured) {
            throw TmdbException(
                code = ERROR_MISSING_KEY,
                message = "TMDB_BEARER_TOKEN (or TMDB_API_KEY) is not set",
            )
        }

        return try {
            val baseUrl = imageBaseUrl ?: tmdbClient.getConfiguration().images.secureBaseUrl.also {
                imageBaseUrl = it
            }
            val trending = tmdbClient.getTrendingAllDay().results
            val movies = tmdbClient.getPopularMovies().results.mapNotNull { it.toTitle(baseUrl, forceType = MediaTypeDto.MOVIE) }
            val series = tmdbClient.getPopularTv().results.mapNotNull { it.toTitle(baseUrl, forceType = MediaTypeDto.SERIES) }
            val hero = trending
                .asSequence()
                .mapNotNull { it.toTitle(baseUrl) }
                .firstOrNull { !it.backdropUrl.isNullOrBlank() }

            HomeResponse(
                hero = hero,
                movies = movies,
                series = series,
            )
        } catch (error: TmdbException) {
            throw error
        } catch (error: Exception) {
            throw TmdbException(
                code = ERROR_UPSTREAM,
                message = error.message ?: "Failed to load catalog from TMDB",
                cause = error,
            )
        }
    }

    private fun TmdbMediaItem.toTitle(
        imageBaseUrl: String,
        forceType: String? = null,
    ): TitleDto? {
        val resolvedType = forceType ?: when (mediaType) {
            "movie" -> MediaTypeDto.MOVIE
            "tv" -> MediaTypeDto.SERIES
            else -> return null
        }
        val displayName = when (resolvedType) {
            MediaTypeDto.MOVIE -> title
            MediaTypeDto.SERIES -> name
            else -> title ?: name
        } ?: return null

        return TitleDto(
            id = id,
            mediaType = resolvedType,
            name = displayName,
            overview = overview.orEmpty(),
            posterUrl = posterPath.toAbsoluteUrl(imageBaseUrl, POSTER_SIZE),
            backdropUrl = backdropPath.toAbsoluteUrl(imageBaseUrl, BACKDROP_SIZE),
        )
    }

    private fun String?.toAbsoluteUrl(imageBaseUrl: String, size: String): String? {
        val path = this?.takeIf { it.isNotBlank() } ?: return null
        return "$imageBaseUrl$size$path"
    }

    private companion object {
        const val POSTER_SIZE = "w500"
        const val BACKDROP_SIZE = "w780"
        const val ERROR_MISSING_KEY = "TMDB_KEY_MISSING"
        const val ERROR_UPSTREAM = "TMDB_UPSTREAM_ERROR"
    }
}

class TmdbException(
    val code: String,
    override val message: String,
    override val cause: Throwable? = null,
) : Exception(message, cause)
