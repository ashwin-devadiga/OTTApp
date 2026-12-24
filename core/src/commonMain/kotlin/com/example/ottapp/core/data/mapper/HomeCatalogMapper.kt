package com.example.ottapp.core.data.mapper

import com.example.ottapp.core.common.mapper.Mapper
import com.example.ottapp.core.common.mapper.NullableListMapperImpl
import com.example.ottapp.core.data.dto.HomeResponseDto
import com.example.ottapp.core.data.dto.TitleDto
import com.example.ottapp.core.domain.model.HomeCatalog
import com.example.ottapp.core.domain.model.Title

class HomeCatalogMapper(
    private val titleMapper: TitleMapper,
) : Mapper<HomeResponseDto, HomeCatalog> {

    private val titleListMapper: Mapper<List<TitleDto>, List<Title>> =
        NullableListMapperImpl(titleMapper)

    override fun map(from: HomeResponseDto): HomeCatalog =
        HomeCatalog(
            hero = from.hero?.let(titleMapper::map),
            movies = titleListMapper.map(from.movies),
            series = titleListMapper.map(from.series),
        )
}
