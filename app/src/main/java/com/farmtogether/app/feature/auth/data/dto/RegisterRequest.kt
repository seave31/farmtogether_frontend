package com.farmtogether.app.feature.auth.data.dto

import kotlinx.serialization.Serializable

/** Body of `POST auth/register`. The backend refuses any other field. */
@Serializable
data class RegisterRequest(
    val fullName: String,
    val phone: String,
    val password: String,
    /** "km" or "en". */
    val language: String,
    val email: String? = null,
)
