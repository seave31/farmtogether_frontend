package com.farmtogether.app.feature.farm.data.dto

import kotlinx.serialization.Serializable

/**
 * Body of `POST farms` and `PATCH farms/:farmId`.
 * [areaHa] must not get a default value: it would then be left out when null, and PATCH would keep the old area.
 */
@Serializable
data class CreateFarmRequest(val name: String, val province: String, val areaHa: Double?)
