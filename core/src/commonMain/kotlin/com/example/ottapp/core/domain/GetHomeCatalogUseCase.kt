package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.HomeCatalog

class GetHomeCatalogUseCase(
    private val catalogRepository: CatalogRepository,
) {
    suspend operator fun invoke(): Result<HomeCatalog> = catalogRepository.getHomeCatalog()
}
