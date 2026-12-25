package com.farmtogether.app.feature.crop.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class PlantingStatusDto
{
    @SerialName("growing") GROWING,
    @SerialName("harvested") HARVESTED,
    @SerialName("failed") FAILED,
}

/** [activities] and [harvests] are only sent by `GET plantings/:id`. */
@Serializable
data class PlantingDto(
    val id: String,
    val plot: PlotRefDto,
    val crop: CropDto,
    val plantedOn: String,
    val harvestDue: String? = null,
    val status: PlantingStatusDto,
    val activities: List<CropActivityDto> = emptyList(),
    val harvests: List<HarvestDto> = emptyList(),
)

@Serializable
data class PlotRefDto(val id: String, val name: String)

/** Body of POST and PATCH. No default values: a null that is left out would not clear the old value. */
@Serializable
data class SavePlantingRequest(
    val cropId: String,
    val plantedOn: String,
    val harvestDue: String?,
    val status: PlantingStatusDto,
)
