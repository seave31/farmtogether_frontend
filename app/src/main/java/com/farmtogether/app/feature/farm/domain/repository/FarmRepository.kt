package com.farmtogether.app.feature.farm.domain.repository

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.model.Plot

/** The user's own farms and the plots on them. In the update functions, null clears an optional value. */
interface FarmRepository
{
    suspend fun getFarms(): ApiResult<List<Farm>>
    suspend fun getFarm(farmId: String): ApiResult<Farm>
    suspend fun createFarm(name: String, province: String, areaHa: Double?): ApiResult<Farm>
    suspend fun updateFarm(farmId: String, name: String, province: String, areaHa: Double?): ApiResult<Farm>

    /** Also deletes the farm's plots, plantings, animals and transactions. */
    suspend fun deleteFarm(farmId: String): ApiResult<Unit>

    suspend fun getPlots(farmId: String): ApiResult<List<Plot>>
    suspend fun getPlot(plotId: String): ApiResult<Plot>
    suspend fun createPlot(farmId: String, name: String, areaHa: Double?, soilType: String?): ApiResult<Plot>
    suspend fun updatePlot(plotId: String, name: String, areaHa: Double?, soilType: String?): ApiResult<Plot>

    /** Also deletes the plot's plantings. */
    suspend fun deletePlot(plotId: String): ApiResult<Unit>
}
