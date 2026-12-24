package com.farmtogether.app.feature.farm.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PlotDto(
    val id: String,
    val farmId: String,
    val name: String,
    val areaHa: Double? = null,
    val soilType: String? = null,
)
