package com.farmtogether.app.feature.livestock.data

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.map
import com.farmtogether.app.core.network.safeApiCall
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.AnimalInput
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.model.HealthInput
import com.farmtogether.app.feature.livestock.domain.model.HealthRecord
import com.farmtogether.app.feature.livestock.domain.model.ProductionInput
import com.farmtogether.app.feature.livestock.domain.model.ProductionLog
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LivestockRepositoryImpl @Inject constructor(
    private val api: LivestockApi,
): LivestockRepository
{
    override suspend fun getAnimals(farmId: String, status: AnimalStatus): ApiResult<List<Animal>> =
        safeApiCall { api.getAnimals(farmId, status.name.lowercase()) }.map { body -> body.data.map { it.toDomain() } }

    override suspend fun getAnimal(animalId: String): ApiResult<Animal> =
        safeApiCall { api.getAnimal(animalId) }.map { it.data.toDomain() }

    override suspend fun createAnimal(farmId: String, input: AnimalInput): ApiResult<Animal> =
        safeApiCall { api.createAnimal(farmId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun updateAnimal(animalId: String, input: AnimalInput): ApiResult<Animal> =
        safeApiCall { api.updateAnimal(animalId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun deleteAnimal(animalId: String): ApiResult<Unit> = safeApiCall { api.deleteAnimal(animalId) }

    override suspend fun getDueCare(farmId: String, days: Int): ApiResult<List<DueCare>> =
        safeApiCall { api.getHealthDue(farmId, days) }.map { body -> body.data.mapNotNull { it.toDueCare() } }

    override suspend fun getHealthRecords(animalId: String): ApiResult<List<HealthRecord>> =
        safeApiCall { api.getHealthRecords(animalId) }.map { body -> body.data.map { it.toDomain() } }

    override suspend fun createHealthRecord(animalId: String, input: HealthInput): ApiResult<HealthRecord> =
        safeApiCall { api.createHealthRecord(animalId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun updateHealthRecord(recordId: String, input: HealthInput): ApiResult<HealthRecord> =
        safeApiCall { api.updateHealthRecord(recordId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun deleteHealthRecord(recordId: String): ApiResult<Unit> =
        safeApiCall { api.deleteHealthRecord(recordId) }

    override suspend fun getProductionLogs(animalId: String): ApiResult<List<ProductionLog>> =
        safeApiCall { api.getProductionLogs(animalId) }.map { body -> body.data.map { it.toDomain() } }

    override suspend fun createProductionLog(animalId: String, input: ProductionInput): ApiResult<ProductionLog> =
        safeApiCall { api.createProductionLog(animalId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun updateProductionLog(logId: String, input: ProductionInput): ApiResult<ProductionLog> =
        safeApiCall { api.updateProductionLog(logId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun deleteProductionLog(logId: String): ApiResult<Unit> =
        safeApiCall { api.deleteProductionLog(logId) }
}
