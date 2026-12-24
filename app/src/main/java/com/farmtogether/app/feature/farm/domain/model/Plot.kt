package com.farmtogether.app.feature.farm.domain.model

/** A piece of land on a farm, where crops are planted. */
data class Plot(
    val id: String,
    val farmId: String,
    val name: String,
    val areaHa: Double?,
    val soilType: String?,
)
