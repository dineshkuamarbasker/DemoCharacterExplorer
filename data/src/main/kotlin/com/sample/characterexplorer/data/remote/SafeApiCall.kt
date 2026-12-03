package com.sample.characterexplorer.data.remote

import com.sample.characterexplorer.domain.result.AppResult
import com.sample.characterexplorer.domain.result.DataError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs a network [call] and translates the expected failures into [DataError]s.
 *
 * [CancellationException] is always rethrown so structured concurrency keeps working,
 * and unexpected exceptions (programming errors) are not swallowed.
 */
internal suspend fun <T> safeApiCall(call: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        AppResult.Failure(e.code().toDataError())
    } catch (e: SocketTimeoutException) {
        AppResult.Failure(DataError.TIMEOUT)
    } catch (e: IOException) {
        AppResult.Failure(DataError.NO_INTERNET)
    } catch (e: SerializationException) {
        AppResult.Failure(DataError.SERIALIZATION)
    }

private fun Int.toDataError(): DataError = when (this) {
    404 -> DataError.NOT_FOUND
    408 -> DataError.TIMEOUT
    in 500..599 -> DataError.SERVER
    else -> DataError.UNKNOWN
}
