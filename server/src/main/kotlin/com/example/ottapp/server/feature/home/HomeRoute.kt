package com.example.ottapp.server.feature.home

import com.example.ottapp.server.data.tmdb.TmdbException
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.koin.ktor.ext.inject

fun Route.homeRoute() {
    val getHomeCatalog: GetHomeCatalogUseCase by inject()
    val getTitleDetail: GetTitleDetailUseCase by inject()

    get("/v1/home") {
        val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
        if (page < 1) {
            call.respond(
                status = HttpStatusCode.BadRequest,
                message = ApiErrorResponse(
                    code = "INVALID_PAGE",
                    message = "page must be >= 1",
                ),
            )
            return@get
        }
        try {
            call.respond(HttpStatusCode.OK, getHomeCatalog(page))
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

    get("/v1/titles/{mediaType}/{id}") {
        val mediaType = call.parameters["mediaType"].orEmpty()
        val id = call.parameters["id"]?.toIntOrNull()
        if (id == null) {
            call.respond(
                status = HttpStatusCode.BadRequest,
                message = ApiErrorResponse(
                    code = "INVALID_ID",
                    message = "id must be an integer",
                ),
            )
            return@get
        }
        try {
            call.respond(HttpStatusCode.OK, getTitleDetail(mediaType, id))
        } catch (error: IllegalArgumentException) {
            call.respond(
                status = HttpStatusCode.BadRequest,
                message = ApiErrorResponse(
                    code = "INVALID_MEDIA_TYPE",
                    message = error.message ?: "Invalid mediaType",
                ),
            )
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
