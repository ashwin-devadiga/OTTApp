package com.example.ottapp.core.data.mapper

import com.example.ottapp.core.common.mapper.Mapper
import com.example.ottapp.core.data.dto.TitleDto
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.Title

class TitleMapper : Mapper<TitleDto, Title?> {
    override fun map(from: TitleDto): Title? {
        val type = when (from.mediaType.uppercase()) {
            "MOVIE" -> MediaType.MOVIE
            "SERIES" -> MediaType.SERIES
            else -> return null
        }
        return Title(
            id = from.id,
            mediaType = type,
            name = from.name,
            overview = from.overview,
            posterUrl = from.posterUrl,
            backdropUrl = from.backdropUrl,
        )
    }
}
