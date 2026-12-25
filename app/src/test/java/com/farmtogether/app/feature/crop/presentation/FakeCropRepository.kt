package com.farmtogether.app.feature.crop.presentation

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.crop.domain.model.ActivityInput
import com.farmtogether.app.feature.crop.domain.model.Crop
import com.farmtogether.app.feature.crop.domain.model.CropActivity
import com.farmtogether.app.feature.crop.domain.model.CropCategory
import com.farmtogether.app.feature.crop.domain.model.Harvest
import com.farmtogether.app.feature.crop.domain.model.HarvestInput
import com.farmtogether.app.feature.crop.domain.model.Planting
import com.farmtogether.app.feature.crop.domain.model.PlantingHistory
import com.farmtogether.app.feature.crop.domain.model.PlantingInput
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import java.io.IOException
import kotlinx.coroutines.flow.first

val RICE = Crop("rice", "Rice", "ស្រូវ", CropCategory.RICE, 120)
val CUCUMBER = Crop("cucumber", "Cucumber", "ត្រសក់", CropCategory.VEGETABLE, 50)
val MANGO = Crop("mango", "Mango", "ស្វាយ", CropCategory.FRUIT, null)

fun planting(id: String, crop: Crop = RICE, status: PlantingStatus = PlantingStatus.GROWING) =
    Planting(id, "North field", crop, "2026-12-01", "2027-03-31", status)

class FakeCropRepository: CropRepository
{
    var isOffline = false
    var plantings = listOf<Planting>()
    var activities = listOf<CropActivity>()
    var harvests = listOf<Harvest>()

    /** Every change, in order. */
    val changes = mutableListOf<Pair<String, Any?>>()

    private fun <T> answer(value: () -> T): ApiResult<T> =
        if(isOffline) ApiResult.NetworkError(IOException()) else ApiResult.Success(value())

    private fun <T> change(name: String, input: Any?, value: () -> T): ApiResult<T> = answer { changes += name to input; value() }

    override suspend fun getCrops() = answer { listOf(CUCUMBER, MANGO, RICE) }
    override suspend fun getPlantings(farmId: String, plotId: String) = answer { plantings }
    override suspend fun getGrowingPlantings(farmId: String) = answer { plantings.filter { it.status == PlantingStatus.GROWING } }
    override suspend fun getPlanting(plantingId: String) =
        answer { PlantingHistory(plantings.first { it.id == plantingId }, activities, harvests) }

    override suspend fun createPlanting(plotId: String, input: PlantingInput) = change("create $plotId", input) { planting("new") }
    override suspend fun updatePlanting(plantingId: String, input: PlantingInput) = change("update $plantingId", input) { planting(plantingId) }
    override suspend fun deletePlanting(plantingId: String) = change("delete $plantingId", null) { }

    override suspend fun createActivity(plantingId: String, input: ActivityInput) =
        change("create $plantingId", input) { CropActivity("new", input.type, input.doneOn, input.notes) }

    override suspend fun updateActivity(activityId: String, input: ActivityInput) =
        change("update $activityId", input) { CropActivity(activityId, input.type, input.doneOn, input.notes) }

    override suspend fun deleteActivity(activityId: String) = change("delete $activityId", null) { }

    override suspend fun createHarvest(plantingId: String, input: HarvestInput) =
        change("create $plantingId", input) { Harvest("new", input.harvestedOn, input.quantity, input.unit) }

    override suspend fun updateHarvest(harvestId: String, input: HarvestInput) =
        change("update $harvestId", input) { Harvest(harvestId, input.harvestedOn, input.quantity, input.unit) }

    override suspend fun deleteHarvest(harvestId: String) = change("delete $harvestId", null) { }
}
