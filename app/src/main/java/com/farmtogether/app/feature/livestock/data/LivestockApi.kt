package com.farmtogether.app.feature.livestock.data

import com.farmtogether.app.core.network.ApiResponse
import com.farmtogether.app.feature.livestock.data.dto.AnimalDto
import com.farmtogether.app.feature.livestock.data.dto.HealthRecordDto
import com.farmtogether.app.feature.livestock.data.dto.ProductionLogDto
import com.farmtogether.app.feature.livestock.data.dto.SaveAnimalRequest
import com.farmtogether.app.feature.livestock.data.dto.SaveHealthRecordRequest
import com.farmtogether.app.feature.livestock.data.dto.SaveProductionLogRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Animal, health and production endpoints. Paths are relative to the base URL in NetworkModule (…/api/v1/). */
interface LivestockApi
{
    @GET("farms/{farmId}/animals")
    suspend fun getAnimals(
        @Path("farmId") farmId: String, @Query("status") status: String,
    ): Response<ApiResponse<List<AnimalDto>>>

    @GET("animals/{animalId}")
    suspend fun getAnimal(@Path("animalId") animalId: String): Response<ApiResponse<AnimalDto>>

    @POST("farms/{farmId}/animals")
    suspend fun createAnimal(
        @Path("farmId") farmId: String, @Body body: SaveAnimalRequest,
    ): Response<ApiResponse<AnimalDto>>

    @PATCH("animals/{animalId}")
    suspend fun updateAnimal(
        @Path("animalId") animalId: String, @Body body: SaveAnimalRequest,
    ): Response<ApiResponse<AnimalDto>>

    @DELETE("animals/{animalId}")
    suspend fun deleteAnimal(@Path("animalId") animalId: String): Response<Unit>

    @GET("farms/{farmId}/health-due")
    suspend fun getHealthDue(
        @Path("farmId") farmId: String, @Query("days") days: Int,
    ): Response<ApiResponse<List<HealthRecordDto>>>

    @GET("animals/{animalId}/health-records")
    suspend fun getHealthRecords(@Path("animalId") animalId: String): Response<ApiResponse<List<HealthRecordDto>>>

    @POST("animals/{animalId}/health-records")
    suspend fun createHealthRecord(
        @Path("animalId") animalId: String, @Body body: SaveHealthRecordRequest,
    ): Response<ApiResponse<HealthRecordDto>>

    @PATCH("health-records/{recordId}")
    suspend fun updateHealthRecord(
        @Path("recordId") recordId: String, @Body body: SaveHealthRecordRequest,
    ): Response<ApiResponse<HealthRecordDto>>

    @DELETE("health-records/{recordId}")
    suspend fun deleteHealthRecord(@Path("recordId") recordId: String): Response<Unit>

    @GET("animals/{animalId}/production-logs")
    suspend fun getProductionLogs(@Path("animalId") animalId: String): Response<ApiResponse<List<ProductionLogDto>>>

    @POST("animals/{animalId}/production-logs")
    suspend fun createProductionLog(
        @Path("animalId") animalId: String, @Body body: SaveProductionLogRequest,
    ): Response<ApiResponse<ProductionLogDto>>

    @PATCH("production-logs/{logId}")
    suspend fun updateProductionLog(
        @Path("logId") logId: String, @Body body: SaveProductionLogRequest,
    ): Response<ApiResponse<ProductionLogDto>>

    @DELETE("production-logs/{logId}")
    suspend fun deleteProductionLog(@Path("logId") logId: String): Response<Unit>
}
