package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.HomeCatalog

fun interface CatalogRepository {
    suspend fun getHomeCatalog(): Result<HomeCatalog>
}
