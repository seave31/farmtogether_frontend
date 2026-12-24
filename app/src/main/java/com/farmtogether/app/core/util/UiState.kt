package com.farmtogether.app.core.util

import com.farmtogether.app.core.network.ApiResult

/** State of a screen that loads one thing. */
sealed interface UiState<out T>
{
    data object Loading: UiState<Nothing>
    data class Success<T>(val data: T): UiState<T>
    data class Error(val message: UiText): UiState<Nothing>
}

fun <T> ApiResult<T>.toUiState(): UiState<T> = when(this)
{
    is ApiResult.Success      -> UiState.Success(data)
    is ApiResult.Error        -> UiState.Error(toUiText())
    is ApiResult.NetworkError -> UiState.Error(toUiText())
}
