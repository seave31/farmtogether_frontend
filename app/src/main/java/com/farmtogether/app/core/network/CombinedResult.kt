package com.farmtogether.app.core.network

/** Puts the lists of several calls together. One failure fails it all, because a list with a part missing looks complete. */
fun <T> List<ApiResult<List<T>>>.combined(): ApiResult<List<T>>
{
    val all = mutableListOf<T>()
    forEach { result ->
        when(result)
        {
            is ApiResult.Success      -> all += result.data
            is ApiResult.Error        -> return result
            is ApiResult.NetworkError -> return result
        }
    }
    return ApiResult.Success(all)
}
