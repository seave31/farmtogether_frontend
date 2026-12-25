package com.farmtogether.app.feature.money.data

import androidx.compose.runtime.getValue
import com.farmtogether.app.core.di.ApiModule
import com.farmtogether.app.core.di.NetworkModule
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.money.domain.model.Category
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.domain.model.Transaction
import com.farmtogether.app.feature.money.domain.model.TransactionInput
import com.farmtogether.app.feature.money.domain.model.TransactionType
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Checks requests and parsing against JSON in the backend's format. */
class MoneyRepositoryImplTest
{
    private val server = MockWebServer()
    private lateinit var repository: MoneyRepositoryImpl

    @Before
    fun setUp()
    {
        server.start()
        val retrofit = NetworkModule.provideRetrofit(
            server.url("/api/v1/").toString(), OkHttpClient(), NetworkModule.provideJson()
        )
        repository = MoneyRepositoryImpl(ApiModule.provideMoneyApi(retrofit))
    }

    @After
    fun tearDown() = server.close()

    @Test
    fun `lists built-in and own categories`() = runBlocking {
        reply("""{"data":[{"id":"c1","name":"Seeds","type":"expense","builtIn":true},{"id":"c2","name":"Rent","type":"income","builtIn":false}]}""")

        val categories = (repository.getCategories() as ApiResult.Success).data

        assertEquals(listOf(SEEDS, Category("c2", "Rent", TransactionType.INCOME)), categories)
    }

    @Test
    fun `lists transactions page by page`() = runBlocking {
        reply("""{"data":[$JSON],"nextCursor":"t1"}""")
        reply("""{"data":[],"nextCursor":null}""")

        val first = (repository.getTransactions("f1", "2026-12-01", "2026-12-31") as ApiResult.Success).data
        val second = repository.getTransactions("f1", "2026-12-01", "2026-12-31", TransactionType.EXPENSE, first.nextCursor)

        assertEquals(
            Transaction("t1", "f1", SEEDS, 12000.0, Currency.KHR, "2026-12-20", "For the north field"),
            first.transactions.single(),
        )
        assertNull((second as ApiResult.Success).data.nextCursor)
        assertEquals("/api/v1/farms/f1/transactions?from=2026-12-01&to=2026-12-31&limit=50", server.takeRequest().target)
        assertEquals(
            "/api/v1/farms/f1/transactions?from=2026-12-01&to=2026-12-31&type=expense&cursor=t1&limit=50",
            server.takeRequest().target,
        )
    }

    @Test
    fun `reads totals per currency`() = runBlocking {
        reply("""{"data":{"totals":[{"currency":"USD","income":10.5,"expense":4,"profit":6.5}],"byCategory":[{"categoryId":"c1","categoryName":"Seeds","type":"expense","currency":"USD","total":4}]}}""")

        val totals = (repository.getTotals("f1", "2026-12-01", "2026-12-31") as ApiResult.Success).data

        assertEquals(listOf(MoneyTotals(Currency.USD, 10.5, 4.0)), totals)
        assertEquals(6.5, totals.single().profit, 0.0)
        assertEquals("/api/v1/farms/f1/summary?from=2026-12-01&to=2026-12-31", server.takeRequest().target)
    }

    @Test
    fun `saves without touching a linked planting or animal`() = runBlocking {
        repeat(2) { reply("""{"data":$JSON}""") }
        val input = TransactionInput("c1", 12000.0, Currency.KHR, "2026-12-20", null)
        val body = """{"categoryId":"c1","amount":12000.0,"currency":"KHR","occurredOn":"2026-12-20","note":null}"""

        repository.createTransaction("f1", input)
        repository.updateTransaction("t1", input)

        server.takeRequest().let {
            assertEquals("POST /api/v1/farms/f1/transactions", "${it.method} ${it.target}")
            assertEquals(body, it.body?.utf8())
        }
        server.takeRequest().let {
            assertEquals("PATCH /api/v1/transactions/t1", "${it.method} ${it.target}")
            assertEquals(body, it.body?.utf8())
        }
    }

    @Test
    fun `deletes a transaction`() = runBlocking {
        server.enqueue(MockResponse(code = 204))
        assertTrue(repository.deleteTransaction("t1") is ApiResult.Success)
        assertEquals("DELETE", server.takeRequest().method)
    }

    private fun reply(body: String) = server.enqueue(MockResponse(code = 200, body = body))

    private companion object
    {
        val SEEDS = Category("c1", "Seeds", TransactionType.EXPENSE)
        const val JSON = """{"id":"t1","farmId":"f1","type":"expense","amount":12000,"currency":"KHR","occurredOn":"2026-12-20","category":{"id":"c1","name":"Seeds","type":"expense","builtIn":true},"planting":{"id":"p1","cropNameEn":"Rice","cropNameKm":"ស្រូវ"},"animal":null,"note":"For the north field","createdAt":"2026-12-20T03:00:00.000Z","updatedAt":"2026-12-20T03:00:00.000Z"}"""
    }
}
