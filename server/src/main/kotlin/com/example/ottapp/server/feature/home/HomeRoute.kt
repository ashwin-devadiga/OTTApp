package com.example.ottapp.server.feature.home

import com.example.ottapp.server.data.tmdb.TmdbException
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.koin.ktor.ext.inject

fun Route.homeRoute() {
    val getHomeCatalog: GetHomeCatalogUseCase by inject()

    get("/v1/home") {
        try {
            call.respond(HttpStatusCode.OK, getHomeCatalog())
        } catch (error: TmdbException) {
            call.respond(
                status = HttpStatusCode.BadGateway,
                message = ApiErrorResponse(
                    code = error.code,
                    message = error.message,
                ),
            )
        }
    }
}
