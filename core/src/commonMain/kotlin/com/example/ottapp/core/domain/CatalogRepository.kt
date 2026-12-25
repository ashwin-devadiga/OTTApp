package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.HomePage
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.TitleDetail

interface CatalogRepository {
    suspend fun getHomePage(page: Int): Result<HomePage>
    suspend fun getTitleDetail(mediaType: MediaType, id: Int): Result<TitleDetail>
}
