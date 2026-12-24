package com.farmtogether.app.feature.auth.domain.model

/** The signed-in user, as the app uses it. */
data class User(
    val id: String,
    val fullName: String,
    /** Always `+855…`. */
    val phone: String,
    val email: String? = null,
    val province: String? = null,
)
