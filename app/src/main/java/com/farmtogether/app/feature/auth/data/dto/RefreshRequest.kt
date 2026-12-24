package com.farmtogether.app.feature.auth.data.dto

import kotlinx.serialization.Serializable

/** Body of `POST auth/refresh` and `POST auth/logout`. */
@Serializable
data class RefreshRequest(val refreshToken: String)

/** Result of `POST auth/refresh`. Refresh tokens work once, so both tokens must be replaced. */
@Serializable
data class TokensDto(val accessToken: String, val refreshToken: String)
