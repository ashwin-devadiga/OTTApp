package com.example.ottapp.core.data

import com.example.ottapp.core.data.dto.ApiErrorDto
import com.example.ottapp.core.data.dto.HomeResponseDto
import com.example.ottapp.core.data.dto.TitleDetailDto
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.MediaType
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.parameter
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

    suspend fun getHome(page: Int): Result<HomeResponseDto> =
        request {
            httpClient.get("$baseUrl$HOME_PATH") {
                accept(ContentType.Application.Json)
                parameter("page", page)
            }
        }

    suspend fun getTitle(mediaType: MediaType, id: Int): Result<TitleDetailDto> {
        val typePath = when (mediaType) {
            MediaType.MOVIE -> "MOVIE"
            MediaType.SERIES -> "SERIES"
        }
        return request {
            httpClient.get("$baseUrl$TITLES_PATH/$typePath/$id") {
                accept(ContentType.Application.Json)
            }
        }
    }

    private suspend inline fun <reified T> request(
        crossinline call: suspend () -> io.ktor.client.statement.HttpResponse,
    ): Result<T> =
        try {
            val response = call()
            when (response.status) {
                HttpStatusCode.OK -> Result.Success(response.body())
                HttpStatusCode.BadRequest -> {
                    val raw = runCatching { response.body<String>() }.getOrDefault("")
                    val error = runCatching { json.decodeFromString<ApiErrorDto>(raw) }.getOrNull()
                    Result.Error(
                        AppError.Validation(
                            error?.message?.takeIf { it.isNotBlank() }
                                ?: "Bad request (${response.status.value})",
                        ),
                    )
                }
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
            Result.Error(AppError.Network)
        }

    private companion object {
        const val HOME_PATH = "/v1/home"
        const val TITLES_PATH = "/v1/titles"
    }
}
