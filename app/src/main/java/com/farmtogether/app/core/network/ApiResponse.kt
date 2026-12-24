package com.farmtogether.app.core.network

import kotlinx.serialization.Serializable

/** Every successful response with a body is wrapped as `{ "data": … }`. */
@Serializable
data class ApiResponse<T>(val data: T)
