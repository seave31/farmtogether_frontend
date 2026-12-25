package com.farmtogether.app.feature.money.data

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.map
import com.farmtogether.app.core.network.safeApiCall
import com.farmtogether.app.feature.money.domain.model.Category
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.domain.model.Transaction
import com.farmtogether.app.feature.money.domain.model.TransactionInput
import com.farmtogether.app.feature.money.domain.model.TransactionPage
import com.farmtogether.app.feature.money.domain.model.TransactionType
import com.farmtogether.app.feature.money.domain.repository.MoneyRepository
import javax.inject.Inject
import javax.inject.Singleton

private const val PAGE_SIZE = 50

@Singleton
class MoneyRepositoryImpl @Inject constructor(
    private val api: MoneyApi,
): MoneyRepository
{
    override suspend fun getCategories(): ApiResult<List<Category>> =
        safeApiCall { api.getCategories() }.map { body -> body.data.map { it.toDomain() } }

    override suspend fun getTransactions(
        farmId: String, from: String, to: String, type: TransactionType?, cursor: String?,
    ): ApiResult<TransactionPage> =
        safeApiCall { api.getTransactions(farmId, from, to, type?.name?.lowercase(), cursor, PAGE_SIZE) }
            .map { page -> TransactionPage(page.data.map { it.toDomain() }, page.nextCursor) }

    override suspend fun getTotals(farmId: String, from: String, to: String): ApiResult<List<MoneyTotals>> =
        safeApiCall { api.getSummary(farmId, from, to) }.map { body -> body.data.totals.map { it.toDomain() } }

    override suspend fun getTransaction(transactionId: String): ApiResult<Transaction> =
        safeApiCall { api.getTransaction(transactionId) }.map { it.data.toDomain() }

    override suspend fun createTransaction(farmId: String, input: TransactionInput): ApiResult<Transaction> =
        safeApiCall { api.createTransaction(farmId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun updateTransaction(transactionId: String, input: TransactionInput): ApiResult<Transaction> =
        safeApiCall { api.updateTransaction(transactionId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun deleteTransaction(transactionId: String): ApiResult<Unit> =
        safeApiCall { api.deleteTransaction(transactionId) }
}
