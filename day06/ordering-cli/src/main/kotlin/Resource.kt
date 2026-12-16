package org.example

import java.io.IOException


sealed interface Resource<out T> {
    data object Loading : Resource<Nothing>
    data class Success<out T>(val data: T) : Resource<T>
    data class Failure(val error: AppError) : Resource<Nothing>
}



sealed interface AppError {
    data object Network :  AppError
    data class NotFound(val id: String) : AppError
    data class Unknown(val message: String?) : AppError
    data object EmptyCart : AppError
}

    inline fun <T, R> Resource<T>.map(transform: (T) -> R): Resource<R> = when(this){
        Resource.Loading -> Resource.Loading
        is Resource.Success -> Resource.Success(transform(data))
        is Resource.Failure -> this
    }

inline fun <T, R> Resource<T>.fold(
    onLoading: () -> R,
    onSuccess: (T) -> R,
    onFailure: (AppError) -> R,
): R = when(this){
    Resource.Loading -> onLoading()
    is Resource.Success -> onSuccess(data)
    is Resource.Failure -> onFailure(this.error)
}

fun <T> Resource<T>.getOrNull(): T? = if (this is Resource.Success) data else null

/** IOException -> Network, anything else -> Unknown(message) */
fun <T> Result<T>.toResource(): Resource<T> = fold(
    onSuccess = { value -> Resource.Success(value) },
    onFailure = { exception ->
        Resource.Failure(
            if (exception is IOException) AppError.Network
            else AppError.Unknown(exception.message)
        )
    },
)