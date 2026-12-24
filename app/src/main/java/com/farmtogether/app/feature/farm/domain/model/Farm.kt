package com.farmtogether.app.feature.farm.domain.model

data class Farm(
    val id: String,
    val name: String,
    val province: String,
    val areaHa: Double?,
    val plotCount: Int,
    val animalCount: Int,
)
