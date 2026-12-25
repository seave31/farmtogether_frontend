package com.farmtogether.app.feature.money.presentation

import androidx.lifecycle.SavedStateHandle
import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.util.Month
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.domain.model.TransactionInput
import com.farmtogether.app.feature.money.domain.model.TransactionPage
import com.farmtogether.app.feature.money.domain.model.TransactionType
import com.farmtogether.app.feature.money.domain.model.sumByCurrency
import com.farmtogether.app.feature.money.presentation.form.TransactionFormViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoneyViewModelsTest
{
    private val money = FakeMoneyRepository()
    private val farms = FakeFarms(listOf(farm("f1"), farm("f2")))

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    // ---------- Money tab ----------

    private fun moneyViewModel() = MoneyViewModel(farms, money).apply { load() }

    private val MoneyViewModel.content get() = (state.value.content as UiState.Success).data

    @Test
    fun `starts with the first farm and this month`()
    {
        val viewModel = moneyViewModel()

        assertEquals("f1", viewModel.state.value.farmId)
        assertEquals("f1 ${Month.current().firstDay} null null", money.listCalls.single())
    }

    @Test
    fun `changing farm, month or filter loads again`()
    {
        val viewModel = moneyViewModel()
        viewModel.onFarmChange("f2")
        viewModel.onMonthChange(-1)
        viewModel.onFilterChange(TransactionType.INCOME)
        assertEquals("f2 ${Month.current().plus(-1).firstDay} INCOME null", money.listCalls.last())
    }

    @Test
    fun `there is nothing after the current month`()
    {
        val viewModel = moneyViewModel()
        viewModel.onMonthChange(1)
        assertEquals(Month.current(), viewModel.state.value.month)
    }

    @Test
    fun `more transactions are added to the end`()
    {
        money.pages = mapOf(
            null to TransactionPage(listOf(transaction("a")), "a"),
            "a" to TransactionPage(listOf(transaction("b")), null),
        )
        val viewModel = moneyViewModel()
        viewModel.loadMore()
        viewModel.loadMore()

        assertEquals(listOf("a", "b"), viewModel.content.transactions.map { it.id })
        assertEquals(2, money.listCalls.size)
    }

    @Test
    fun `a failed refresh keeps the list, a failed first load shows the error`()
    {
        money.pages = mapOf(null to TransactionPage(listOf(transaction("a")), null))
        val viewModel = moneyViewModel()
        money.isOffline = true

        viewModel.load()
        assertEquals("a", viewModel.content.transactions.single().id)

        viewModel.onMonthChange(-1)
        assertTrue(viewModel.state.value.content is UiState.Error)
    }

    @Test
    fun `without farms there is nothing to load`()
    {
        farms.farms = emptyList()
        val viewModel = moneyViewModel()
        assertNull(viewModel.state.value.farmId)
        assertTrue(viewModel.state.value.content is UiState.Success && money.listCalls.isEmpty())
    }

    // ---------- Totals on Home ----------

    @Test
    fun `totals of several farms are added per currency`()
    {
        val all = listOf(
            MoneyTotals(Currency.KHR, 100.0, 40.0), MoneyTotals(Currency.USD, 5.0, 0.0), MoneyTotals(Currency.KHR, 10.0, 30.0)
        )
        assertEquals(
            listOf(MoneyTotals(Currency.KHR, 110.0, 70.0), MoneyTotals(Currency.USD, 5.0, 0.0)), all.sumByCurrency()
        )
    }

    // ---------- Form ----------

    private fun form(vararg arguments: Pair<String, String>) =
        TransactionFormViewModel(SavedStateHandle(mapOf(*arguments)), farms, money)

    @Test
    fun `a new transaction needs an amount and a category`()
    {
        val viewModel = form("farmId" to "f2")
        viewModel.save()
        with(viewModel.state.value) { assertTrue(amountError != null && categoryError != null) }
        assertNull(money.saved)

        viewModel.onAmountChange("10,000")
        viewModel.onCategoryChange("seeds")
        viewModel.onNoteChange("  ")
        viewModel.save()
        assertTrue(viewModel.state.value.isFinished)
        assertEquals("f2" to TransactionInput("seeds", 10_000.0, Currency.KHR, today(), null), money.saved)
    }

    @Test
    fun `changing the type clears the category`()
    {
        val viewModel = form()
        viewModel.onCategoryChange("seeds")
        viewModel.onTypeChange(TransactionType.INCOME)
        assertNull(viewModel.state.value.categoryId)
        assertEquals(listOf(SALES), viewModel.state.value.categoriesOfType)
    }

    @Test
    fun `editing starts from the saved values`()
    {
        val viewModel = form("transactionId" to "t1")
        with(viewModel.state.value) {
            assertEquals(TransactionType.INCOME, type)
            assertEquals("5000", amount)
            assertEquals("2026-12-20", occurredOn)
            assertTrue(farms.isEmpty())
        }
        viewModel.save()
        assertEquals("t1", money.saved?.first)
    }

    @Test
    fun `a rejected field is marked and can be corrected`()
    {
        money.saveFailure = ApiResult.Error(400, ApiError(ApiError.VALIDATION_ERROR, fields = mapOf("amount" to "Too big")))
        val viewModel = form()
        viewModel.onAmountChange("5")
        viewModel.onCategoryChange("seeds")
        viewModel.save()
        with(viewModel.state.value) { assertTrue(amountError != null && ! isBusy && ! isFinished) }
    }

    @Test
    fun `without a farm the form explains what to do`()
    {
        farms.farms = emptyList()
        assertTrue(form().state.value.loaded is UiState.Error)
    }
}
