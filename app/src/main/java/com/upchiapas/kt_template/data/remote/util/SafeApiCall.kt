package com.upchiapas.kt_template.data.remote.util

import com.upchiapas.kt_template.data.remote.dto.ApiErrorResponseDto
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

suspend fun <T, R> safeApiCall(
    json: Json = Json { ignoreUnknownKeys = true },
    apiCall: suspend () -> Response<T>,
    transform: (T) -> R
): Resource<R> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Resource.Success(transform(body))
            } else {
                Resource.Error("Respuesta vacía del servidor")
            }
        } else {
            val errorBodyString = response.errorBody()?.string()
            val errorMessage = if (!errorBodyString.isNullOrBlank()) {
                runCatching {
                    val errorDto = json.decodeFromString<ApiErrorResponseDto>(errorBodyString)
                    errorDto.error?.message
                }.getOrNull() ?: "Error de servidor (${response.code()})"
            } else {
                "Error de servidor (${response.code()})"
            }
            Resource.Error(errorMessage)
        }
    } catch (e: IOException) {
        Resource.Error("Error de conexión a la red", e)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Ocurrió un error inesperado", e)
    }
}

suspend fun <T> safeApiCall(
    json: Json = Json { ignoreUnknownKeys = true },
    apiCall: suspend () -> Response<T>
): Resource<T> = safeApiCall(json = json, apiCall = apiCall, transform = { it })
