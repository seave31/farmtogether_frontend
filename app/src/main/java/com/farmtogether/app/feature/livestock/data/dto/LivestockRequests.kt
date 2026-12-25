package com.farmtogether.app.feature.livestock.data.dto

import kotlinx.serialization.Serializable

// Bodies of the POST and PATCH calls. Nothing here may get a default value: it would then be left out when null,
// and PATCH would keep the old value instead of clearing it.

@Serializable
data class SaveAnimalRequest(
    val species: SpeciesDto,
    val breed: String?,
    val tag: String?,
    val quantity: Int,
    val sex: AnimalSexDto?,
    val bornOn: String?,
    val status: AnimalStatusDto,
)

@Serializable
data class SaveHealthRecordRequest(
    val type: HealthTypeDto,
    val doneOn: String,
    val nextDue: String?,
    val notes: String?,
)

@Serializable
data class SaveProductionLogRequest(
    val type: ProductionTypeDto,
    val quantity: Double,
    val unit: String,
    val loggedOn: String,
)
