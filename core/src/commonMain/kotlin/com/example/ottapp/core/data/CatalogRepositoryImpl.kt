package com.example.ottapp.core.data

import com.example.ottapp.core.data.mapper.HomeCatalogMapper
import com.example.ottapp.core.domain.CatalogRepository
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.HomeCatalog

class CatalogRepositoryImpl(
    private val ottApiClient: OttApiClient,
    private val homeCatalogMapper: HomeCatalogMapper,
) : CatalogRepository {
    override suspend fun getHomeCatalog(): Result<HomeCatalog> =
        when (val result = ottApiClient.getHome()) {
            is Result.Success -> Result.Success(homeCatalogMapper.map(result.value))
            is Result.Error -> result
        }
}
