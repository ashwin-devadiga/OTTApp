package com.example.ottapp.server.data.tmdb

import com.example.ottapp.server.feature.home.HomeResponse
import com.example.ottapp.server.feature.home.MediaTypeDto
import com.example.ottapp.server.feature.home.RailDto
import com.example.ottapp.server.feature.home.TitleDetailDto
import com.example.ottapp.server.feature.home.TitleDto

class TmdbCatalogRepository(
    private val tmdbClient: TmdbClient,
    private val config: TmdbConfig,
) {
    @Volatile
    private var imageBaseUrl: String? = null

    suspend fun getHomeCatalog(page: Int): HomeResponse {
        requireConfigured()
        require(page >= 1) { "page must be >= 1" }

        return try {
            val baseUrl = ensureImageBaseUrl()
            val totalPages = (RAIL_DEFS.size + RAILS_PER_PAGE - 1) / RAILS_PER_PAGE
            val start = (page - 1) * RAILS_PER_PAGE
            val defs = RAIL_DEFS.drop(start).take(RAILS_PER_PAGE)

            var hero: TitleDto? = null
            val rails = defs.map { def ->
                val items = def.fetch(tmdbClient).results.mapNotNull { item ->
                    item.toTitle(baseUrl, forceType = def.forceType)
                }
                if (def.id == RAIL_TRENDING && page == 1) {
                    hero = items.firstOrNull { !it.backdropUrl.isNullOrBlank() }
                        ?: items.firstOrNull()
                }
                RailDto(
                    id = def.id,
                    title = def.title,
                    items = items,
                )
            }

            HomeResponse(
                hero = if (page == 1) hero else null,
                rails = rails,
                page = page,
                totalPages = totalPages,
            )
        } catch (error: TmdbException) {
            throw error
        } catch (error: IllegalArgumentException) {
            throw error
        } catch (error: Exception) {
            throw TmdbException(
                code = ERROR_UPSTREAM,
                message = error.message ?: "Failed to load catalog from TMDB",
                cause = error,
            )
        }
    }

    suspend fun getTitleDetail(mediaType: String, id: Int): TitleDetailDto {
        requireConfigured()
        val normalized = mediaType.uppercase()
        require(normalized == MediaTypeDto.MOVIE || normalized == MediaTypeDto.SERIES) {
            "mediaType must be MOVIE or SERIES"
        }

        return try {
            val baseUrl = ensureImageBaseUrl()
            val detail = when (normalized) {
                MediaTypeDto.MOVIE -> tmdbClient.getMovieDetail(id)
                else -> tmdbClient.getTvDetail(id)
            }
            val related = loadRelated(normalized, id, baseUrl)
            detail.toDetail(baseUrl, normalized, related)
        } catch (error: TmdbException) {
            throw error
        } catch (error: IllegalArgumentException) {
            throw error
        } catch (error: Exception) {
            throw TmdbException(
                code = ERROR_UPSTREAM,
                message = error.message ?: "Failed to load title from TMDB",
                cause = error,
            )
        }
    }

    private fun requireConfigured() {
        if (!config.isConfigured) {
            throw TmdbException(
                code = ERROR_MISSING_KEY,
                message = "TMDB_BEARER_TOKEN (or TMDB_API_KEY) is not set",
            )
        }
    }

    private suspend fun ensureImageBaseUrl(): String =
        imageBaseUrl ?: tmdbClient.getConfiguration().images.secureBaseUrl.also {
            imageBaseUrl = it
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

    private suspend fun loadRelated(
        mediaType: String,
        id: Int,
        imageBaseUrl: String,
    ): List<TitleDto> =
        try {
            val response = when (mediaType) {
                MediaTypeDto.MOVIE -> tmdbClient.getMovieRecommendations(id)
                else -> tmdbClient.getTvRecommendations(id)
            }
            response.results
                .mapNotNull { item ->
                    item.toTitle(imageBaseUrl, forceType = mediaType)
                }
                .take(RELATED_LIMIT)
        } catch (_: Exception) {
            emptyList()
        }

    private fun TmdbTitleDetailResponse.toDetail(
        imageBaseUrl: String,
        mediaType: String,
        related: List<TitleDto>,
    ): TitleDetailDto {
        val displayName = when (mediaType) {
            MediaTypeDto.MOVIE -> title
            MediaTypeDto.SERIES -> name
            else -> title ?: name
        }.orEmpty()

        val date = when (mediaType) {
            MediaTypeDto.MOVIE -> releaseDate
            else -> firstAirDate
        }
        val runtime = when (mediaType) {
            MediaTypeDto.MOVIE -> runtime?.takeIf { it > 0 }
            else -> episodeRunTime.firstOrNull()?.takeIf { it > 0 }
        }

        return TitleDetailDto(
            id = id,
            mediaType = mediaType,
            name = displayName,
            overview = overview.orEmpty(),
            tagline = tagline.orEmpty(),
            releaseYear = date.toYear(),
            runtimeMinutes = runtime,
            voteAverage = voteAverage,
            genres = genres.map { it.name }.filter { it.isNotBlank() },
            status = status.orEmpty(),
            numberOfSeasons = numberOfSeasons?.takeIf { mediaType == MediaTypeDto.SERIES },
            numberOfEpisodes = numberOfEpisodes?.takeIf { mediaType == MediaTypeDto.SERIES },
            posterUrl = posterPath.toAbsoluteUrl(imageBaseUrl, POSTER_SIZE),
            backdropUrl = backdropPath.toAbsoluteUrl(imageBaseUrl, BACKDROP_SIZE),
            related = related,
        )
    }

    private fun String?.toYear(): String {
        val value = this?.takeIf { it.length >= 4 } ?: return ""
        return value.take(4).takeIf { it.all(Char::isDigit) }.orEmpty()
    }

    private fun String?.toAbsoluteUrl(imageBaseUrl: String, size: String): String? {
        val path = this?.takeIf { it.isNotBlank() } ?: return null
        return "$imageBaseUrl$size$path"
    }

    private data class RailDef(
        val id: String,
        val title: String,
        val forceType: String?,
        val fetch: suspend (TmdbClient) -> TmdbPagedResponse,
    )

    private companion object {
        const val POSTER_SIZE = "w500"
        const val BACKDROP_SIZE = "w780"
        const val ERROR_MISSING_KEY = "TMDB_KEY_MISSING"
        const val ERROR_UPSTREAM = "TMDB_UPSTREAM_ERROR"
        const val RAILS_PER_PAGE = 3
        const val RELATED_LIMIT = 12
        const val RAIL_TRENDING = "trending"

        val RAIL_DEFS = listOf(
            RailDef(RAIL_TRENDING, "Trending", null) { it.getTrendingAllDay() },
            RailDef("popular_movies", "Popular movies", MediaTypeDto.MOVIE) { it.getPopularMovies() },
            RailDef("popular_series", "Popular series", MediaTypeDto.SERIES) { it.getPopularTv() },
            RailDef("top_rated_movies", "Top rated movies", MediaTypeDto.MOVIE) { it.getTopRatedMovies() },
            RailDef("top_rated_series", "Top rated series", MediaTypeDto.SERIES) { it.getTopRatedTv() },
            RailDef("now_playing", "Now playing", MediaTypeDto.MOVIE) { it.getNowPlayingMovies() },
            RailDef("upcoming", "Upcoming movies", MediaTypeDto.MOVIE) { it.getUpcomingMovies() },
            RailDef("on_the_air", "On the air", MediaTypeDto.SERIES) { it.getOnTheAirTv() },
        )
    }
}

class TmdbException(
    val code: String,
    override val message: String,
    override val cause: Throwable? = null,
) : Exception(message, cause)
