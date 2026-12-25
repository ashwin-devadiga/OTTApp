package com.example.ottapp.core.data

import com.example.ottapp.core.data.mapper.HomePageMapper
import com.example.ottapp.core.data.mapper.TitleDetailMapper
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.CatalogRepository
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.HomePage
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.TitleDetail

class CatalogRepositoryImpl(
    private val ottApiClient: OttApiClient,
    private val homePageMapper: HomePageMapper,
    private val titleDetailMapper: TitleDetailMapper,
) : CatalogRepository {
    override suspend fun getHomePage(page: Int): Result<HomePage> =
        when (val result = ottApiClient.getHome(page)) {
            is Result.Success -> Result.Success(homePageMapper.map(result.value))
            is Result.Error -> result
        }

    override suspend fun getTitleDetail(mediaType: MediaType, id: Int): Result<TitleDetail> =
        when (val result = ottApiClient.getTitle(mediaType, id)) {
            is Result.Success -> {
                val mapped = titleDetailMapper.map(result.value)
                if (mapped != null) {
                    Result.Success(mapped)
                } else {
                    Result.Error(AppError.Unknown("Unsupported media type"))
                }
            }
            is Result.Error -> result
        }
}
