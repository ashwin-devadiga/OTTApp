package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.HomePage

class GetHomePageUseCase(
    private val catalogRepository: CatalogRepository,
) {
    suspend operator fun invoke(page: Int): Result<HomePage> =
        catalogRepository.getHomePage(page)
}
