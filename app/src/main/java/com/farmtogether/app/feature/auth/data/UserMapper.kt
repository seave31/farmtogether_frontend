package com.farmtogether.app.feature.auth.data

import com.farmtogether.app.feature.auth.data.dto.UserDto
import com.farmtogether.app.feature.auth.domain.model.User

fun UserDto.toDomain(): User = User(
    id = id,
    fullName = fullName,
    phone = phone,
    email = email,
    province = province,
)
