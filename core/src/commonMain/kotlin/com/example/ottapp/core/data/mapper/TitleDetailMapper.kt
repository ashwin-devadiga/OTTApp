package com.example.ottapp.core.data.mapper

import com.example.ottapp.core.common.mapper.Mapper
import com.example.ottapp.core.data.dto.TitleDetailDto
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.TitleDetail

class TitleDetailMapper : Mapper<TitleDetailDto, TitleDetail?> {
    override fun map(from: TitleDetailDto): TitleDetail? {
        val type = when (from.mediaType.uppercase()) {
            "MOVIE" -> MediaType.MOVIE
            "SERIES" -> MediaType.SERIES
            else -> return null
        }
        return TitleDetail(
            id = from.id,
            mediaType = type,
            name = from.name,
            overview = from.overview,
            tagline = from.tagline,
            releaseYear = from.releaseYear,
            runtimeMinutes = from.runtimeMinutes,
            voteAverage = from.voteAverage,
            genres = from.genres,
            status = from.status,
            numberOfSeasons = from.numberOfSeasons,
            numberOfEpisodes = from.numberOfEpisodes,
            posterUrl = from.posterUrl,
            backdropUrl = from.backdropUrl,
        )
    }
}
