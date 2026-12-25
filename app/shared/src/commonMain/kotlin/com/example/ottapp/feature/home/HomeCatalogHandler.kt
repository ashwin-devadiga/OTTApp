package com.example.ottapp.feature.home

import com.example.ottapp.core.domain.GetHomePageUseCase
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.HomePage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class HomeCatalogHandler(
    private val getHomePageUseCase: GetHomePageUseCase,
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun load(page: Int): Result<HomePage> = withContext(ioDispatcher) {
        getHomePageUseCase(page)
    }
}
