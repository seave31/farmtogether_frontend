package com.farmtogether.app.feature.crop.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ActivityTypeDto
{
    @SerialName("water") WATER,
    @SerialName("fertilize") FERTILIZE,
    @SerialName("spray") SPRAY,
    @SerialName("weed") WEED,
    @SerialName("other") OTHER,
}

@Serializable
data class CropActivityDto(val id: String, val type: ActivityTypeDto, val doneOn: String, val notes: String? = null)

/** Body of POST and PATCH. No default values: a null that is left out would not clear the old value. */
@Serializable
data class SaveActivityRequest(val type: ActivityTypeDto, val doneOn: String, val notes: String?)
