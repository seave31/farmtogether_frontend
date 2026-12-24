package com.farmtogether.app.core.network

import kotlinx.serialization.SerializationException
import retrofit2.Response
import java.io.IOException

/**
 * Runs a Retrofit call and turns every outcome into an [ApiResult], so callers never need try/catch.
 *
 * ```
 * safeApiCall { api.me() }.map { it.data }
 * ```
 *
 * Declare endpoints that answer 204 as `Response<Unit>`.
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T>
{
    return try
    {
        val response = call()
        if(response.isSuccessful)
        {
            // Retrofit gives a null body only for 204/205, i.e. when T is Unit
            @Suppress("UNCHECKED_CAST")
            ApiResult.Success(response.body() ?: Unit as T)
        }
        else
        {
            ApiResult.Error(code = response.code(), error = ApiError.parse(response.errorBody()?.string()))
        }
    }
    catch(e: IOException)
    {
        ApiResult.NetworkError(e)
    }
    catch(e: SerializationException)
    {
        // The server answered with something other than the expected JSON
        ApiResult.Error(code = 0, error = ApiError(code = ApiError.INVALID_RESPONSE, message = e.message))
    }
}
