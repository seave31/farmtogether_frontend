package com.farmtogether.app.feature.auth.data.dto

import kotlinx.serialization.Serializable

/** Result of `POST auth/register` and `POST auth/login`. */
@Serializable
data class AuthResponse(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String,
)
