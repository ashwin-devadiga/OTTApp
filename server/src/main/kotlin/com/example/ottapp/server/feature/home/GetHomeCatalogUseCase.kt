package com.example.ottapp.server.feature.home

import com.example.ottapp.server.data.tmdb.TmdbCatalogRepository

class GetHomeCatalogUseCase(
    private val catalogRepository: TmdbCatalogRepository,
) {
    suspend operator fun invoke(page: Int): HomeResponse =
        catalogRepository.getHomeCatalog(page)
}
