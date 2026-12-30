package com.example.ottapp.server.feature.auth

import com.example.ottapp.server.feature.home.ApiErrorResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.koin.ktor.ext.inject

fun Route.authRoute() {
    val registerUseCase: RegisterUseCase by inject()
    val loginUseCase: LoginUseCase by inject()
    val getMeUseCase: GetMeUseCase by inject()
    val logoutUseCase: LogoutUseCase by inject()

    route("/v1/auth") {
        post("/register") {
            try {
                val body = call.receive<RegisterRequest>()
                call.respond(HttpStatusCode.Created, registerUseCase(body))
            } catch (error: AuthValidationException) {
                call.respond(
                    status = HttpStatusCode.BadRequest,
                    message = ApiErrorResponse(code = error.code, message = error.message),
                )
            } catch (error: AuthConflictException) {
                call.respond(
                    status = HttpStatusCode.Conflict,
                    message = ApiErrorResponse(code = error.code, message = error.message),
                )
            }
        }

        post("/login") {
            try {
                val body = call.receive<LoginRequest>()
                call.respond(HttpStatusCode.OK, loginUseCase(body))
            } catch (error: AuthValidationException) {
                call.respond(
                    status = HttpStatusCode.BadRequest,
                    message = ApiErrorResponse(code = error.code, message = error.message),
                )
            } catch (error: AuthUnauthorizedException) {
                call.respond(
                    status = HttpStatusCode.Unauthorized,
                    message = ApiErrorResponse(code = error.code, message = error.message),
                )
            }
        }

        get("/me") {
            try {
                val authorization = call.request.headers[HttpHeaders.Authorization]
                call.respond(HttpStatusCode.OK, getMeUseCase(authorization))
            } catch (error: AuthUnauthorizedException) {
                call.respond(
                    status = HttpStatusCode.Unauthorized,
                    message = ApiErrorResponse(code = error.code, message = error.message),
                )
            }
        }

        post("/logout") {
            val authorization = call.request.headers[HttpHeaders.Authorization]
            logoutUseCase(authorization)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}
