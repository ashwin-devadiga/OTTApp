package com.example.ottapp.core.common.mapper

/**
 * Generic DTO ↔ domain mapper (RoboBlueprint / clean-architecture style).
 */
fun interface Mapper<in From, out To> {
    fun map(from: From): To
}

fun interface ListMapper<in From, out To> : Mapper<List<From>, List<To>>

open class ListMapperImpl<From, To>(
    private val mapper: Mapper<From, To>,
) : ListMapper<From, To> {
    override fun map(from: List<From>): List<To> = from.map(mapper::map)
}

/**
 * Maps a list while dropping null results from an optional item mapper.
 */
open class NullableListMapperImpl<From, To : Any>(
    private val mapper: Mapper<From, To?>,
) : Mapper<List<From>, List<To>> {
    override fun map(from: List<From>): List<To> = from.mapNotNull(mapper::map)
}
