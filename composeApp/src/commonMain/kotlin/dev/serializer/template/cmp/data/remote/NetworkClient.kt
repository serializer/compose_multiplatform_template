package dev.serializer.template.cmp.data.remote

import dev.serializer.template.cmp.util.AppException
import dev.serializer.template.cmp.util.Result
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.JsonConvertException
import kotlinx.io.IOException
import kotlinx.coroutines.CancellationException

class NetworkClient(
    @PublishedApi internal val httpClient: HttpClient,
    @PublishedApi internal val baseUrl: String = ""
) {
    suspend inline fun <reified T> get(
        endpoint: String,
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        httpClient.get(buildUrl(endpoint)) {
            headers.forEach { (key, value) -> header(key, value) }
        }
    }

    suspend inline fun <reified T, reified B> post(
        endpoint: String,
        body: B,
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        httpClient.post(buildUrl(endpoint)) {
            contentType(ContentType.Application.Json)
            headers.forEach { (key, value) -> header(key, value) }
            setBody(body)
        }
    }

    suspend inline fun <reified T> post(
        endpoint: String,
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        httpClient.post(buildUrl(endpoint)) {
            headers.forEach { (key, value) -> header(key, value) }
        }
    }

    suspend inline fun <reified T, reified B> put(
        endpoint: String,
        body: B,
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        httpClient.put(buildUrl(endpoint)) {
            contentType(ContentType.Application.Json)
            headers.forEach { (key, value) -> header(key, value) }
            setBody(body)
        }
    }

    suspend inline fun <reified T, reified B> patch(
        endpoint: String,
        body: B,
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        httpClient.patch(buildUrl(endpoint)) {
            contentType(ContentType.Application.Json)
            headers.forEach { (key, value) -> header(key, value) }
            setBody(body)
        }
    }

    suspend inline fun <reified T> delete(
        endpoint: String,
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        httpClient.delete(buildUrl(endpoint)) {
            headers.forEach { (key, value) -> header(key, value) }
        }
    }

    @PublishedApi
    internal fun buildUrl(endpoint: String): String {
        return when {
            endpoint.startsWith("http://") || endpoint.startsWith("https://") -> endpoint
            baseUrl.isEmpty() -> endpoint
            baseUrl.endsWith("/") && endpoint.startsWith("/") -> "$baseUrl${endpoint.drop(1)}"
            baseUrl.endsWith("/") || endpoint.startsWith("/") -> "$baseUrl$endpoint"
            else -> "$baseUrl/$endpoint"
        }
    }

    @PublishedApi
    internal suspend inline fun <reified T> safeApiCall(
        crossinline apiCall: suspend () -> HttpResponse
    ): Result<T> {
        return try {
            val response = apiCall()
            handleResponse(response)
        } catch (e: CancellationException) {
            throw e // Don't catch cancellation
        } catch (e: JsonConvertException) {
            Result.Error(AppException.SerializationException(cause = e))
        } catch (e: IOException) {
            Result.Error(AppException.NetworkException(cause = e))
        } catch (e: Exception) {
            Result.Error(AppException.UnknownException(e.message ?: "Unknown error", e))
        }
    }

    @PublishedApi
    internal suspend inline fun <reified T> handleResponse(response: HttpResponse): Result<T> {
        return when {
            response.status.isSuccess() -> {
                try {
                    Result.Success(response.body<T>())
                } catch (e: Exception) {
                    Result.Error(AppException.SerializationException(cause = e))
                }
            }
            response.status.value in 400..499 -> {
                Result.Error(
                    AppException.ClientException(
                        message = "Client error: ${response.status.description}",
                        code = response.status.value
                    )
                )
            }
            response.status.value in 500..599 -> {
                Result.Error(
                    AppException.ServerException(
                        message = "Server error: ${response.status.description}",
                        code = response.status.value
                    )
                )
            }
            else -> {
                Result.Error(
                    AppException.UnknownException(
                        message = "Unexpected response: ${response.status.value}"
                    )
                )
            }
        }
    }
}

// Extension functions for cleaner API
suspend inline fun <reified T> NetworkClient.getOrNull(
    endpoint: String,
    headers: Map<String, String> = emptyMap()
): T? = get<T>(endpoint, headers).getOrNull()

suspend inline fun <reified T> NetworkClient.getOrThrow(
    endpoint: String,
    headers: Map<String, String> = emptyMap()
): T = get<T>(endpoint, headers).getOrThrow()
