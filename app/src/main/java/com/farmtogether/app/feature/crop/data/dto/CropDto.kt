package com.farmtogether.app.feature.crop.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The enum constants have the same names as those of the domain enums; only the JSON is lowercase.

@Serializable
enum class CropCategoryDto
{
    @SerialName("rice") RICE,
    @SerialName("vegetable") VEGETABLE,
    @SerialName("fruit") FRUIT,
    @SerialName("other") OTHER,
}

@Serializable
data class CropDto(
    val id: String,
    val nameEn: String,
    val nameKm: String,
    val category: CropCategoryDto,
    val growDays: Int? = null,
)
