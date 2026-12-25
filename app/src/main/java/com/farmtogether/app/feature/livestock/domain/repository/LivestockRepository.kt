package com.farmtogether.app.feature.livestock.domain.repository

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.AnimalInput
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.model.HealthInput
import com.farmtogether.app.feature.livestock.domain.model.HealthRecord
import com.farmtogether.app.feature.livestock.domain.model.ProductionInput
import com.farmtogether.app.feature.livestock.domain.model.ProductionLog

/** Animals on the user's farms, with their health and production. In the update functions, null clears an optional value. */
interface LivestockRepository
{
    suspend fun getAnimals(farmId: String, status: AnimalStatus): ApiResult<List<Animal>>
    suspend fun getAnimal(animalId: String): ApiResult<Animal>
    suspend fun createAnimal(farmId: String, input: AnimalInput): ApiResult<Animal>
    suspend fun updateAnimal(animalId: String, input: AnimalInput): ApiResult<Animal>

    /** Also deletes its health records and production logs. */
    suspend fun deleteAnimal(animalId: String): ApiResult<Unit>

    /** Care of active animals that is due within [days] days, and everything overdue; soonest first. */
    suspend fun getDueCare(farmId: String, days: Int): ApiResult<List<DueCare>>

    /** Newest first. */
    suspend fun getHealthRecords(animalId: String): ApiResult<List<HealthRecord>>
    suspend fun createHealthRecord(animalId: String, input: HealthInput): ApiResult<HealthRecord>
    suspend fun updateHealthRecord(recordId: String, input: HealthInput): ApiResult<HealthRecord>
    suspend fun deleteHealthRecord(recordId: String): ApiResult<Unit>

    /** Newest first. */
    suspend fun getProductionLogs(animalId: String): ApiResult<List<ProductionLog>>
    suspend fun createProductionLog(animalId: String, input: ProductionInput): ApiResult<ProductionLog>
    suspend fun updateProductionLog(logId: String, input: ProductionInput): ApiResult<ProductionLog>
    suspend fun deleteProductionLog(logId: String): ApiResult<Unit>
}
