package com.sample.characterexplorer.domain.result

/**
 * Outcome of an operation that can fail in an expected way.
 *
 * Expected failures are modelled as values instead of exceptions so that callers
 * are forced by the compiler to handle them.
 */
sealed interface AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>
    data class Failure(val error: DataError) : AppResult<Nothing>
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}
