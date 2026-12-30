package com.farmtogether.app.feature.crop.data

import com.farmtogether.app.core.network.ApiResponse
import com.farmtogether.app.feature.crop.data.dto.CropActivityDto
import com.farmtogether.app.feature.crop.data.dto.CropDto
import com.farmtogether.app.feature.crop.data.dto.HarvestDto
import com.farmtogether.app.feature.crop.data.dto.PlantingDto
import com.farmtogether.app.feature.crop.data.dto.SaveActivityRequest
import com.farmtogether.app.feature.crop.data.dto.SaveHarvestRequest
import com.farmtogether.app.feature.crop.data.dto.SavePlantingRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Crop, planting, activity and harvest endpoints. Paths are relative to the base URL in NetworkModule (…/api/v1/). */
interface CropApi
{
    @GET("crops")
    suspend fun getCrops(): Response<ApiResponse<List<CropDto>>>

    @GET("farms/{farmId}/plantings")
    suspend fun getPlantings(
        @Path("farmId") farmId: String,
        @Query("plotId") plotId: String? = null,
        @Query("status") status: String? = null,
    ): Response<ApiResponse<List<PlantingDto>>>

    @GET("plantings/{plantingId}")
    suspend fun getPlanting(@Path("plantingId") plantingId: String): Response<ApiResponse<PlantingDto>>

    @POST("plots/{plotId}/plantings")
    suspend fun createPlanting(
        @Path("plotId") plotId: String, @Body body: SavePlantingRequest,
    ): Response<ApiResponse<PlantingDto>>

    @PATCH("plantings/{plantingId}")
    suspend fun updatePlanting(
        @Path("plantingId") plantingId: String, @Body body: SavePlantingRequest,
    ): Response<ApiResponse<PlantingDto>>

    @DELETE("plantings/{plantingId}")
    suspend fun deletePlanting(@Path("plantingId") plantingId: String): Response<Unit>

    @POST("plantings/{plantingId}/activities")
    suspend fun createActivity(
        @Path("plantingId") plantingId: String, @Body body: SaveActivityRequest,
    ): Response<ApiResponse<CropActivityDto>>

    @PATCH("activities/{activityId}")
    suspend fun updateActivity(
        @Path("activityId") activityId: String, @Body body: SaveActivityRequest,
    ): Response<ApiResponse<CropActivityDto>>

    @DELETE("activities/{activityId}")
    suspend fun deleteActivity(@Path("activityId") activityId: String): Response<Unit>

    @POST("plantings/{plantingId}/harvests")
    suspend fun createHarvest(
        @Path("plantingId") plantingId: String, @Body body: SaveHarvestRequest,
    ): Response<ApiResponse<HarvestDto>>

    @PATCH("harvests/{harvestId}")
    suspend fun updateHarvest(
        @Path("harvestId") harvestId: String, @Body body: SaveHarvestRequest,
    ): Response<ApiResponse<HarvestDto>>

    @DELETE("harvests/{harvestId}")
    suspend fun deleteHarvest(@Path("harvestId") harvestId: String): Response<Unit>
}
