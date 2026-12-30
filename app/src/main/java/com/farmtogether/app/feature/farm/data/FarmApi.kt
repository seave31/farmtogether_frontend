package com.farmtogether.app.feature.farm.data

import com.farmtogether.app.core.network.ApiResponse
import com.farmtogether.app.feature.farm.data.dto.CreateFarmRequest
import com.farmtogether.app.feature.farm.data.dto.CreatePlotRequest
import com.farmtogether.app.feature.farm.data.dto.FarmDto
import com.farmtogether.app.feature.farm.data.dto.PlotDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/** Farm and plot endpoints. Paths are relative to the base URL in NetworkModule (…/api/v1/). */
interface FarmApi
{
    @GET("farms")
    suspend fun getFarms(): Response<ApiResponse<List<FarmDto>>>

    @GET("farms/{farmId}")
    suspend fun getFarm(@Path("farmId") farmId: String): Response<ApiResponse<FarmDto>>

    @POST("farms")
    suspend fun createFarm(@Body body: CreateFarmRequest): Response<ApiResponse<FarmDto>>

    @PATCH("farms/{farmId}")
    suspend fun updateFarm(@Path("farmId") farmId: String, @Body body: CreateFarmRequest): Response<ApiResponse<FarmDto>>

    @DELETE("farms/{farmId}")
    suspend fun deleteFarm(@Path("farmId") farmId: String): Response<Unit>

    @GET("farms/{farmId}/plots")
    suspend fun getPlots(@Path("farmId") farmId: String): Response<ApiResponse<List<PlotDto>>>

    @GET("plots/{plotId}")
    suspend fun getPlot(@Path("plotId") plotId: String): Response<ApiResponse<PlotDto>>

    @POST("farms/{farmId}/plots")
    suspend fun createPlot(@Path("farmId") farmId: String, @Body body: CreatePlotRequest): Response<ApiResponse<PlotDto>>

    @PATCH("plots/{plotId}")
    suspend fun updatePlot(@Path("plotId") plotId: String, @Body body: CreatePlotRequest): Response<ApiResponse<PlotDto>>

    @DELETE("plots/{plotId}")
    suspend fun deletePlot(@Path("plotId") plotId: String): Response<Unit>
}
