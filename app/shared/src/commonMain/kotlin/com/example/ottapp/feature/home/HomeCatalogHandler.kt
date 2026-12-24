package com.example.ottapp.feature.home

import com.example.ottapp.core.domain.GetHomeCatalogUseCase
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.HomeCatalog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class HomeCatalogHandler(
    private val getHomeCatalogUseCase: GetHomeCatalogUseCase,
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun load(): Result<HomeCatalog> = withContext(ioDispatcher) {
        getHomeCatalogUseCase()
    }
}
