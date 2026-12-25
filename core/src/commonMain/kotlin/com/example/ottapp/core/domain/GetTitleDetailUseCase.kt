package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.TitleDetail

class GetTitleDetailUseCase(
    private val catalogRepository: CatalogRepository,
) {
    suspend operator fun invoke(mediaType: MediaType, id: Int): Result<TitleDetail> =
        catalogRepository.getTitleDetail(mediaType, id)
}
