package com.farmtogether.app.feature.auth.data.dto

import kotlinx.serialization.Serializable

/** The signed-in user. */
@Serializable
data class UserDto(
    val id: String,
    val fullName: String,
    /** Always `+855…`. */
    val phone: String,
    val email: String? = null,
    val avatarUrl: String? = null,
    val bio: String? = null,
    val province: String? = null,
    /** "beginner", "intermediate" or "experienced". */
    val experienceLevel: String? = null,
    /** "km" or "en". */
    val language: String,
    /** "farmer" or "admin". */
    val role: String,
)
