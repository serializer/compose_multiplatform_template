package dev.serializer.template.cmp.util

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: AppException) : Result<Nothing>()
    data object Loading : Result<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isLoading: Boolean get() = this is Loading

    fun getOrNull(): T? = (this as? Success)?.data

    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Error -> throw exception
        is Loading -> throw IllegalStateException("Result is still loading")
    }

    fun exceptionOrNull(): AppException? = (this as? Error)?.exception

    inline fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
        is Loading -> this
    }

    inline fun <R> flatMap(transform: (T) -> Result<R>): Result<R> = when (this) {
        is Success -> transform(data)
        is Error -> this
        is Loading -> this
    }

    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }

    inline fun onError(action: (AppException) -> Unit): Result<T> {
        if (this is Error) action(exception)
        return this
    }

    companion object {
        fun <T> success(data: T): Result<T> = Success(data)
        fun error(exception: AppException): Result<Nothing> = Error(exception)
        fun loading(): Result<Nothing> = Loading
    }
}

sealed class AppException(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause) {

    data class NetworkException(
        override val message: String = "Network error occurred",
        val code: Int? = null,
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class ServerException(
        override val message: String = "Server error occurred",
        val code: Int,
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class ClientException(
        override val message: String = "Client error occurred",
        val code: Int,
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class SerializationException(
        override val message: String = "Failed to parse response",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class TimeoutException(
        override val message: String = "Request timed out",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class UnknownException(
        override val message: String = "Unknown error occurred",
        override val cause: Throwable? = null
    ) : AppException(message, cause)
}

// Extension to convert Flow to Result Flow
inline fun <T> resultOf(block: () -> T): Result<T> {
    return try {
        Result.Success(block())
    } catch (e: AppException) {
        Result.Error(e)
    } catch (e: Exception) {
        Result.Error(AppException.UnknownException(e.message ?: "Unknown error", e))
    }
}
