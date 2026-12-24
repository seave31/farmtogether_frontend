package com.farmtogether.app.feature.farm.data.dto

import kotlinx.serialization.Serializable

/**
 * Body of `POST farms/:farmId/plots` and `PATCH plots/:plotId`.
 * No default values, for the same reason as in [CreateFarmRequest].
 */
@Serializable
data class CreatePlotRequest(val name: String, val areaHa: Double?, val soilType: String?)
