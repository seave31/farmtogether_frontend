package com.farmtogether.app.feature.crop.data

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.map
import com.farmtogether.app.core.network.safeApiCall
import com.farmtogether.app.feature.crop.domain.model.ActivityInput
import com.farmtogether.app.feature.crop.domain.model.Crop
import com.farmtogether.app.feature.crop.domain.model.CropActivity
import com.farmtogether.app.feature.crop.domain.model.Harvest
import com.farmtogether.app.feature.crop.domain.model.HarvestInput
import com.farmtogether.app.feature.crop.domain.model.Planting
import com.farmtogether.app.feature.crop.domain.model.PlantingHistory
import com.farmtogether.app.feature.crop.domain.model.PlantingInput
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CropRepositoryImpl @Inject constructor(
    private val api: CropApi,
): CropRepository
{
    override suspend fun getCrops(): ApiResult<List<Crop>> =
        safeApiCall { api.getCrops() }.map { body -> body.data.map { it.toDomain() } }

    override suspend fun getPlantings(farmId: String, plotId: String): ApiResult<List<Planting>> =
        safeApiCall { api.getPlantings(farmId, plotId) }.map { body -> body.data.map { it.toDomain() } }

    override suspend fun getGrowingPlantings(farmId: String): ApiResult<List<Planting>> =
        safeApiCall { api.getPlantings(farmId, status = PlantingStatus.GROWING.name.lowercase()) }
            .map { body -> body.data.map { it.toDomain() } }

    override suspend fun getPlanting(plantingId: String): ApiResult<PlantingHistory> =
        safeApiCall { api.getPlanting(plantingId) }.map { it.data.toHistory() }

    override suspend fun createPlanting(plotId: String, input: PlantingInput): ApiResult<Planting> =
        safeApiCall { api.createPlanting(plotId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun updatePlanting(plantingId: String, input: PlantingInput): ApiResult<Planting> =
        safeApiCall { api.updatePlanting(plantingId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun deletePlanting(plantingId: String): ApiResult<Unit> =
        safeApiCall { api.deletePlanting(plantingId) }

    override suspend fun createActivity(plantingId: String, input: ActivityInput): ApiResult<CropActivity> =
        safeApiCall { api.createActivity(plantingId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun updateActivity(activityId: String, input: ActivityInput): ApiResult<CropActivity> =
        safeApiCall { api.updateActivity(activityId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun deleteActivity(activityId: String): ApiResult<Unit> =
        safeApiCall { api.deleteActivity(activityId) }

    override suspend fun createHarvest(plantingId: String, input: HarvestInput): ApiResult<Harvest> =
        safeApiCall { api.createHarvest(plantingId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun updateHarvest(harvestId: String, input: HarvestInput): ApiResult<Harvest> =
        safeApiCall { api.updateHarvest(harvestId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun deleteHarvest(harvestId: String): ApiResult<Unit> =
        safeApiCall { api.deleteHarvest(harvestId) }
}
