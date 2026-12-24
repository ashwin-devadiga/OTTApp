package com.example.ottapp.core.data

import com.example.ottapp.core.data.dto.ApiErrorDto
import com.example.ottapp.core.data.dto.HomeResponseDto
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.Result
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json

class OttApiClient(
    private val httpClient: HttpClient,
    private val baseUrl: String = ApiConfig.baseUrl,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun getHome(): Result<HomeResponseDto> =
        try {
            val response = httpClient.get("$baseUrl$HOME_PATH") {
                // Avoid Content-Type on GET — it forces a CORS preflight in browsers.
                accept(ContentType.Application.Json)
            }
            when (response.status) {
                HttpStatusCode.OK -> Result.Success(response.body<HomeResponseDto>())
                HttpStatusCode.BadGateway,
                HttpStatusCode.InternalServerError,
                -> {
                    val raw = runCatching { response.body<String>() }.getOrDefault("")
                    val error = runCatching { json.decodeFromString<ApiErrorDto>(raw) }.getOrNull()
                    Result.Error(
                        AppError.Unknown(
                            error?.message?.takeIf { it.isNotBlank() }
                                ?: "Server error (${response.status.value})",
                        ),
                    )
                }
                else -> Result.Error(AppError.Unknown("Unexpected status ${response.status.value}"))
            }
        } catch (_: ClientRequestException) {
            Result.Error(AppError.Network)
        } catch (_: ServerResponseException) {
            Result.Error(AppError.Network)
        } catch (_: Throwable) {
            // Wasm/JS often surfaces fetch failures as Error (not Exception).
            Result.Error(AppError.Network)
        }

    private companion object {
        const val HOME_PATH = "/v1/home"
    }
}
