package com.example.ottapp.server.feature.home

import com.example.ottapp.server.data.tmdb.TmdbCatalogRepository

class GetTitleDetailUseCase(
    private val catalogRepository: TmdbCatalogRepository,
) {
    suspend operator fun invoke(mediaType: String, id: Int): TitleDetailDto =
        catalogRepository.getTitleDetail(mediaType, id)
}
