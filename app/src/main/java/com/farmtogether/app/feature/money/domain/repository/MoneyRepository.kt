package com.farmtogether.app.feature.money.domain.repository

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.money.domain.model.Category
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.domain.model.Transaction
import com.farmtogether.app.feature.money.domain.model.TransactionInput
import com.farmtogether.app.feature.money.domain.model.TransactionPage
import com.farmtogether.app.feature.money.domain.model.TransactionType

/** Income and expenses of the user's farms. Dates are "YYYY-MM-DD", and both ends of a period are included. */
interface MoneyRepository
{
    /** The built-in categories and the user's own. */
    suspend fun getCategories(): ApiResult<List<Category>>

    /** Newest first. [type] null means both. */
    suspend fun getTransactions(
        farmId: String, from: String, to: String, type: TransactionType? = null, cursor: String? = null,
    ): ApiResult<TransactionPage>

    /** One entry per currency that was used; empty when there are no transactions. */
    suspend fun getTotals(farmId: String, from: String, to: String): ApiResult<List<MoneyTotals>>

    suspend fun getTransaction(transactionId: String): ApiResult<Transaction>
    suspend fun createTransaction(farmId: String, input: TransactionInput): ApiResult<Transaction>
    suspend fun updateTransaction(transactionId: String, input: TransactionInput): ApiResult<Transaction>
    suspend fun deleteTransaction(transactionId: String): ApiResult<Unit>
}
