package com.farmtogether.app.feature.money.data

import com.farmtogether.app.core.network.ApiResponse
import com.farmtogether.app.core.network.PagedResponse
import com.farmtogether.app.feature.money.data.dto.CategoryDto
import com.farmtogether.app.feature.money.data.dto.SaveTransactionRequest
import com.farmtogether.app.feature.money.data.dto.SummaryDto
import com.farmtogether.app.feature.money.data.dto.TransactionDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Category, transaction and summary endpoints. Paths are relative to the base URL in NetworkModule (…/api/v1/). */
interface MoneyApi
{
    @GET("categories")
    suspend fun getCategories(): Response<ApiResponse<List<CategoryDto>>>

    /** Parameters that are null are left out of the URL. */
    @GET("farms/{farmId}/transactions")
    suspend fun getTransactions(
        @Path("farmId") farmId: String,
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("type") type: String?,
        @Query("cursor") cursor: String?,
        @Query("limit") limit: Int,
    ): Response<PagedResponse<TransactionDto>>

    @GET("farms/{farmId}/summary")
    suspend fun getSummary(
        @Path("farmId") farmId: String,
        @Query("from") from: String,
        @Query("to") to: String,
    ): Response<ApiResponse<SummaryDto>>

    @GET("transactions/{transactionId}")
    suspend fun getTransaction(@Path("transactionId") transactionId: String): Response<ApiResponse<TransactionDto>>

    @POST("farms/{farmId}/transactions")
    suspend fun createTransaction(
        @Path("farmId") farmId: String, @Body body: SaveTransactionRequest,
    ): Response<ApiResponse<TransactionDto>>

    @PATCH("transactions/{transactionId}")
    suspend fun updateTransaction(
        @Path("transactionId") transactionId: String, @Body body: SaveTransactionRequest,
    ): Response<ApiResponse<TransactionDto>>

    @DELETE("transactions/{transactionId}")
    suspend fun deleteTransaction(@Path("transactionId") transactionId: String): Response<Unit>
}
