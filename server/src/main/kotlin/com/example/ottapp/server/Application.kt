package com.example.ottapp.server

import com.example.ottapp.server.data.tmdb.loadTmdbConfig
import com.example.ottapp.server.di.serverModule
import com.example.ottapp.server.feature.auth.authRoute
import com.example.ottapp.server.feature.home.ApiErrorResponse
import com.example.ottapp.server.feature.home.homeRoute
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.netty.EngineMain
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun main(args: Array<String>) {
    EngineMain.main(args)
}

fun Application.module() {
    val tmdbConfig = loadTmdbConfig()
    install(Koin) {
        slf4jLogger()
        modules(serverModule(tmdbConfig))
    }
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
                prettyPrint = false
            },
        )
    }
    install(CORS) {
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Options)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.Accept)
        anyHost()
    }
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = ApiErrorResponse(
                    code = "INTERNAL_ERROR",
                    message = cause.message ?: "Unexpected server error",
                ),
            )
        }
    }

    routing {
        get("/health") {
            call.respondText("OK")
        }
        homeRoute()
        authRoute()
    }
}
