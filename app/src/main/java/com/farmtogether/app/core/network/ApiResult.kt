package com.farmtogether.app.core.network

import java.io.IOException

/** Result of a backend call, produced by [safeApiCall]. */
sealed interface ApiResult<out T>
{
    /** 2xx response. [data] is the parsed body. */
    data class Success<T>(val data: T): ApiResult<T>

    /** Non-2xx response from the server. [error] is the parsed body, if it could be read. */
    data class Error(val code: Int, val error: ApiError): ApiResult<Nothing>

    /** The request never got a response (no connection, timeout, server down). */
    data class NetworkError(val cause: IOException): ApiResult<Nothing>
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when(this)
{
    is ApiResult.Success      -> ApiResult.Success(transform(data))
    is ApiResult.Error        -> this
    is ApiResult.NetworkError -> this
}

/** Continues with another call when this one succeeded; otherwise passes the failure on. */
inline fun <T, R> ApiResult<T>.andThen(next: (T) -> ApiResult<R>): ApiResult<R> = when(this)
{
    is ApiResult.Success      -> next(data)
    is ApiResult.Error        -> this
    is ApiResult.NetworkError -> this
}

inline fun <T> ApiResult<T>.onSuccess(action: (T) -> Unit): ApiResult<T>
{
    if(this is ApiResult.Success) action(data)
    return this
}

inline fun <T> ApiResult<T>.onFailure(action: (ApiResult<Nothing>) -> Unit): ApiResult<T>
{
    if(this is ApiResult.Error) action(this)
    if(this is ApiResult.NetworkError) action(this)
    return this
}
