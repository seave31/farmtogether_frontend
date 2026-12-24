package com.farmtogether.app.feature.farm.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class FarmDto(
    val id: String,
    val name: String,
    val province: String,
    val areaHa: Double? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val plotCount: Int = 0,
    val animalCount: Int = 0,
)
