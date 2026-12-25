package com.farmtogether.app.feature.crop.domain.repository

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.crop.domain.model.ActivityInput
import com.farmtogether.app.feature.crop.domain.model.Crop
import com.farmtogether.app.feature.crop.domain.model.CropActivity
import com.farmtogether.app.feature.crop.domain.model.Harvest
import com.farmtogether.app.feature.crop.domain.model.HarvestInput
import com.farmtogether.app.feature.crop.domain.model.Planting
import com.farmtogether.app.feature.crop.domain.model.PlantingHistory
import com.farmtogether.app.feature.crop.domain.model.PlantingInput

/** Crops on the user's plots, with their activities and harvests. In the update functions, null clears an optional value. */
interface CropRepository
{
    /** The list that all farmers pick from, by English name. */
    suspend fun getCrops(): ApiResult<List<Crop>>

    /** Last planted first. */
    suspend fun getPlantings(farmId: String, plotId: String): ApiResult<List<Planting>>

    /** Everything that grows on any plot of the farm. */
    suspend fun getGrowingPlantings(farmId: String): ApiResult<List<Planting>>
    suspend fun getPlanting(plantingId: String): ApiResult<PlantingHistory>
    suspend fun createPlanting(plotId: String, input: PlantingInput): ApiResult<Planting>
    suspend fun updatePlanting(plantingId: String, input: PlantingInput): ApiResult<Planting>

    /** Also deletes its activities and harvests. */
    suspend fun deletePlanting(plantingId: String): ApiResult<Unit>

    suspend fun createActivity(plantingId: String, input: ActivityInput): ApiResult<CropActivity>
    suspend fun updateActivity(activityId: String, input: ActivityInput): ApiResult<CropActivity>
    suspend fun deleteActivity(activityId: String): ApiResult<Unit>

    suspend fun createHarvest(plantingId: String, input: HarvestInput): ApiResult<Harvest>
    suspend fun updateHarvest(harvestId: String, input: HarvestInput): ApiResult<Harvest>
    suspend fun deleteHarvest(harvestId: String): ApiResult<Unit>
}
