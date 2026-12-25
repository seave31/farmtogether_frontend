package com.farmtogether.app.feature.crop.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class HarvestUnitDto
{
    @SerialName("kg") KG,
    @SerialName("ton") TON,
}

@Serializable
data class HarvestDto(val id: String, val harvestedOn: String, val quantity: Double, val unit: HarvestUnitDto)

/** Body of POST and PATCH. */
@Serializable
data class SaveHarvestRequest(val harvestedOn: String, val quantity: Double, val unit: HarvestUnitDto)
