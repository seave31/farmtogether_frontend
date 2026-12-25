package com.farmtogether.app.feature.livestock.presentation

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.AnimalInput
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.model.HealthInput
import com.farmtogether.app.feature.livestock.domain.model.HealthRecord
import com.farmtogether.app.feature.livestock.domain.model.ProductionInput
import com.farmtogether.app.feature.livestock.domain.model.ProductionLog
import com.farmtogether.app.feature.livestock.domain.model.Species
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import java.io.IOException
import kotlinx.coroutines.flow.first

fun animal(id: String, tag: String? = "Batch $id", farmId: String = "f1") =
    Animal(id, farmId, Species.CHICKEN, "Local", tag, 120, null, "2026-10-01", AnimalStatus.ACTIVE)

class FakeLivestockRepository: LivestockRepository
{
    var isOffline = false
    var failUpdates = false
    var animals = listOf<Animal>()
    var care = mapOf<String, List<DueCare>>()
    var records = listOf<HealthRecord>()
    var logs = listOf<ProductionLog>()

    /** Every change, in order. */
    val changes = mutableListOf<Pair<String, Any?>>()

    private fun <T> answer(value: () -> T): ApiResult<T> =
        if(isOffline) ApiResult.NetworkError(IOException()) else ApiResult.Success(value())

    private fun <T> change(name: String, input: Any?, value: () -> T): ApiResult<T> = answer { changes += name to input; value() }

    override suspend fun getAnimals(farmId: String, status: AnimalStatus) =
        answer { animals.filter { it.farmId == farmId && it.status == status } }

    override suspend fun getAnimal(animalId: String) = answer { animals.first { it.id == animalId } }
    override suspend fun createAnimal(farmId: String, input: AnimalInput) = change("create $farmId", input) { animal("new") }
    override suspend fun updateAnimal(animalId: String, input: AnimalInput) = change("update $animalId", input) { animal(animalId) }
    override suspend fun deleteAnimal(animalId: String) = change("delete $animalId", null) { }

    override suspend fun getDueCare(farmId: String, days: Int) = answer { care[farmId].orEmpty() }
    override suspend fun getHealthRecords(animalId: String) = answer { records }
    override suspend fun createHealthRecord(animalId: String, input: HealthInput) =
        change("create $animalId", input) { HealthRecord("new", input.type, input.doneOn, input.nextDue, input.notes) }

    override suspend fun updateHealthRecord(recordId: String, input: HealthInput): ApiResult<HealthRecord>
    {
        if(failUpdates) return ApiResult.NetworkError(IOException())
        return change("update $recordId", input) { HealthRecord(recordId, input.type, input.doneOn, input.nextDue, input.notes) }
    }

    override suspend fun deleteHealthRecord(recordId: String) = change("delete $recordId", null) { }

    override suspend fun getProductionLogs(animalId: String) = answer { logs }
    override suspend fun createProductionLog(animalId: String, input: ProductionInput) =
        change("create $animalId", input) { ProductionLog("new", input.type, input.quantity, input.unit, input.loggedOn) }

    override suspend fun updateProductionLog(logId: String, input: ProductionInput) =
        change("update $logId", input) { ProductionLog(logId, input.type, input.quantity, input.unit, input.loggedOn) }

    override suspend fun deleteProductionLog(logId: String) = change("delete $logId", null) { }
}
