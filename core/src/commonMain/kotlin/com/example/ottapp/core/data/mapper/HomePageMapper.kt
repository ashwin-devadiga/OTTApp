package com.example.ottapp.core.data.mapper

import com.example.ottapp.core.common.mapper.Mapper
import com.example.ottapp.core.common.mapper.NullableListMapperImpl
import com.example.ottapp.core.data.dto.HomeResponseDto
import com.example.ottapp.core.data.dto.RailDto
import com.example.ottapp.core.data.dto.TitleDto
import com.example.ottapp.core.domain.model.HomePage
import com.example.ottapp.core.domain.model.Rail
import com.example.ottapp.core.domain.model.Title

class HomePageMapper(
    private val titleMapper: TitleMapper,
) : Mapper<HomeResponseDto, HomePage> {

    private val titleListMapper: Mapper<List<TitleDto>, List<Title>> =
        NullableListMapperImpl(titleMapper)

    override fun map(from: HomeResponseDto): HomePage =
        HomePage(
            hero = from.hero?.let(titleMapper::map),
            rails = from.rails.map { it.toRail() },
            page = from.page,
            totalPages = from.totalPages.coerceAtLeast(1),
        )

    private fun RailDto.toRail(): Rail =
        Rail(
            id = id,
            title = title,
            items = titleListMapper.map(items),
        )
}
