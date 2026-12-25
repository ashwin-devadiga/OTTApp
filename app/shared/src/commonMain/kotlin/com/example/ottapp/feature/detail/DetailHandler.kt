package com.example.ottapp.feature.detail

import com.example.ottapp.core.domain.GetTitleDetailUseCase
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.TitleDetail
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class DetailHandler(
    private val getTitleDetailUseCase: GetTitleDetailUseCase,
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun load(mediaType: MediaType, id: Int): Result<TitleDetail> =
        withContext(ioDispatcher) {
            getTitleDetailUseCase(mediaType, id)
        }
}
