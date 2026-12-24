package com.farmtogether.app.feature.auth.data.dto

import kotlinx.serialization.Serializable

/** Body of `POST auth/login`. */
@Serializable
data class LoginRequest(val phone: String, val password: String)
