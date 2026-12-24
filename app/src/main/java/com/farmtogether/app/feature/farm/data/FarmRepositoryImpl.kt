package com.farmtogether.app.feature.farm.data

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.map
import com.farmtogether.app.core.network.safeApiCall
import com.farmtogether.app.feature.farm.data.dto.CreateFarmRequest
import com.farmtogether.app.feature.farm.data.dto.CreatePlotRequest
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.model.Plot
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FarmRepositoryImpl @Inject constructor(
    private val api: FarmApi,
): FarmRepository
{
    override suspend fun getFarms(): ApiResult<List<Farm>> =
        safeApiCall { api.getFarms() }.map { body -> body.data.map { it.toDomain() } }

    override suspend fun getFarm(farmId: String): ApiResult<Farm> =
        safeApiCall { api.getFarm(farmId) }.map { it.data.toDomain() }

    override suspend fun createFarm(name: String, province: String, areaHa: Double?): ApiResult<Farm> =
        safeApiCall { api.createFarm(CreateFarmRequest(name, province, areaHa)) }.map { it.data.toDomain() }

    override suspend fun updateFarm(farmId: String, name: String, province: String, areaHa: Double?): ApiResult<Farm> =
        safeApiCall { api.updateFarm(farmId, CreateFarmRequest(name, province, areaHa)) }.map { it.data.toDomain() }

    override suspend fun deleteFarm(farmId: String): ApiResult<Unit> = safeApiCall { api.deleteFarm(farmId) }

    override suspend fun getPlots(farmId: String): ApiResult<List<Plot>> =
        safeApiCall { api.getPlots(farmId) }.map { body -> body.data.map { it.toDomain() } }

    override suspend fun getPlot(plotId: String): ApiResult<Plot> =
        safeApiCall { api.getPlot(plotId) }.map { it.data.toDomain() }

    override suspend fun createPlot(farmId: String, name: String, areaHa: Double?, soilType: String?): ApiResult<Plot> =
        safeApiCall { api.createPlot(farmId, CreatePlotRequest(name, areaHa, soilType)) }.map { it.data.toDomain() }

    override suspend fun updatePlot(plotId: String, name: String, areaHa: Double?, soilType: String?): ApiResult<Plot> =
        safeApiCall { api.updatePlot(plotId, CreatePlotRequest(name, areaHa, soilType)) }.map { it.data.toDomain() }

    override suspend fun deletePlot(plotId: String): ApiResult<Unit> = safeApiCall { api.deletePlot(plotId) }
}
