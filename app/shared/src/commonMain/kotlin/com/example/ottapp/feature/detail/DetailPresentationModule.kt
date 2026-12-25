package com.example.ottapp.feature.detail

import com.example.ottapp.core.common.di.DispatcherNames
import com.example.ottapp.core.domain.model.MediaType
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

val detailPresentationModule = module {
    factory { DetailReducer() }
    factory {
        DetailHandler(
            getTitleDetailUseCase = get(),
            ioDispatcher = get<CoroutineDispatcher>(named(DispatcherNames.IO)),
        )
    }
    viewModel { (mediaType: MediaType, titleId: Int) ->
        DetailViewModel(
            mediaType = mediaType,
            titleId = titleId,
            reducer = get(),
            detailHandler = get(),
        )
    }
}
