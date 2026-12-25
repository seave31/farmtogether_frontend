package com.farmtogether.app.feature.money.presentation

import androidx.compose.runtime.getValue
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.model.Plot
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.money.domain.model.Category
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.domain.model.Transaction
import com.farmtogether.app.feature.money.domain.model.TransactionInput
import com.farmtogether.app.feature.money.domain.model.TransactionPage
import com.farmtogether.app.feature.money.domain.model.TransactionType
import com.farmtogether.app.feature.money.domain.repository.MoneyRepository
import java.io.IOException

val SEEDS = Category("seeds", "Seeds", TransactionType.EXPENSE)
val SALES = Category("sales", "Crop sales", TransactionType.INCOME)

fun transaction(id: String, category: Category = SEEDS) =
    Transaction(id, "f1", category, 5000.0, Currency.KHR, "2026-12-20", null)

val OFFLINE = ApiResult.NetworkError(IOException())

class FakeMoneyRepository: MoneyRepository
{
    var isOffline = false
    val totals = mutableMapOf<String, List<MoneyTotals>>()

    /** Pages by cursor; null is the first page. */
    var pages = mapOf<String?, TransactionPage>(null to TransactionPage(emptyList(), null))
    val listCalls = mutableListOf<String>()
    var saved: Pair<String, TransactionInput>? = null
    var saveFailure: ApiResult<Nothing>? = null

    private fun <T> answer(value: () -> T): ApiResult<T> = if(isOffline) OFFLINE else ApiResult.Success(value())

    override suspend fun getCategories() = answer { listOf(SEEDS, SALES) }

    override suspend fun getTransactions(
        farmId: String, from: String, to: String, type: TransactionType?, cursor: String?,
    ): ApiResult<TransactionPage>
    {
        listCalls += "$farmId $from $type $cursor"
        return answer { pages.getValue(cursor) }
    }

    override suspend fun getTotals(farmId: String, from: String, to: String) = answer { totals[farmId].orEmpty() }
    override suspend fun getTransaction(transactionId: String) = answer { transaction(transactionId, SALES) }
    override suspend fun createTransaction(farmId: String, input: TransactionInput) = save(farmId, input)
    override suspend fun updateTransaction(transactionId: String, input: TransactionInput) = save(transactionId, input)
    override suspend fun deleteTransaction(transactionId: String) = answer { }

    private fun save(id: String, input: TransactionInput): ApiResult<Transaction>
    {
        saved = id to input
        return saveFailure ?: ApiResult.Success(transaction("new"))
    }
}

/** Only answers the list of farms and single plots. */
class FakeFarms(var farms: List<Farm>): FarmRepository
{
    override suspend fun getFarms(): ApiResult<List<Farm>> = ApiResult.Success(farms)

    override suspend fun getFarm(farmId: String) = error("Not used")
    override suspend fun createFarm(name: String, province: String, areaHa: Double?) = error("Not used")
    override suspend fun updateFarm(farmId: String, name: String, province: String, areaHa: Double?) = error("Not used")
    override suspend fun deleteFarm(farmId: String) = error("Not used")
    override suspend fun getPlots(farmId: String) = error("Not used")
    override suspend fun getPlot(plotId: String) = ApiResult.Success(Plot(plotId, "f1", "North field", 1.0, "Clay"))
    override suspend fun createPlot(farmId: String, name: String, areaHa: Double?, soilType: String?) = error("Not used")
    override suspend fun updatePlot(plotId: String, name: String, areaHa: Double?, soilType: String?) = error("Not used")
    override suspend fun deletePlot(plotId: String) = error("Not used")
}

fun farm(id: String) = Farm(id, "Farm $id", "Takeo", null, plotCount = 0, animalCount = 0)
