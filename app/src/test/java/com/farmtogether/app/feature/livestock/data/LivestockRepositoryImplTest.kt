package com.farmtogether.app.feature.livestock.data

import androidx.compose.runtime.getValue
import com.farmtogether.app.core.di.ApiModule
import com.farmtogether.app.core.di.NetworkModule
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.AnimalInput
import com.farmtogether.app.feature.livestock.domain.model.AnimalSex
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.model.HealthInput
import com.farmtogether.app.feature.livestock.domain.model.HealthType
import com.farmtogether.app.feature.livestock.domain.model.ProductionInput
import com.farmtogether.app.feature.livestock.domain.model.ProductionLog
import com.farmtogether.app.feature.livestock.domain.model.ProductionType
import com.farmtogether.app.feature.livestock.domain.model.Species
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Checks requests and parsing against JSON in the backend's format. */
class LivestockRepositoryImplTest
{
    private val server = MockWebServer()
    private lateinit var repository: LivestockRepositoryImpl

    @Before
    fun setUp()
    {
        server.start()
        val retrofit = NetworkModule.provideRetrofit(
            server.url("/api/v1/").toString(), OkHttpClient(), NetworkModule.provideJson()
        )
        repository = LivestockRepositoryImpl(ApiModule.provideLivestockApi(retrofit))
    }

    @After
    fun tearDown() = server.close()

    @Test
    fun `lists animals by status`() = runBlocking {
        reply("""{"data":[$ANIMAL]}""")
        val animals = (repository.getAnimals("f1", AnimalStatus.SOLD) as ApiResult.Success).data
        assertEquals(
            Animal("a1", "f1", Species.CHICKEN, null, "Batch A", 120, null, "2026-10-01", AnimalStatus.ACTIVE), animals.single()
        )
        assertEquals("/api/v1/farms/f1/animals?status=sold", server.takeRequest().target)
    }

    @Test
    fun `ignores the money totals of a single animal`() = runBlocking {
        reply("""{"data":${ANIMAL.dropLast(1)},"money":[]}}""")
        assertEquals("a1", (repository.getAnimal("a1") as ApiResult.Success).data.id)
    }

    @Test
    fun `sends empty animal fields as null so they are cleared`() = runBlocking {
        reply("""{"data":$ANIMAL}""")
        repository.updateAnimal("a1", AnimalInput(Species.PIG, null, null, 3, AnimalSex.FEMALE, null, AnimalStatus.DEAD))
        server.takeRequest().let {
            assertEquals("PATCH /api/v1/animals/a1", "${it.method} ${it.target}")
            assertEquals(
                """{"species":"pig","breed":null,"tag":null,"quantity":3,"sex":"female","bornOn":null,"status":"dead"}""",
                it.body?.utf8(),
            )
        }
    }

    @Test
    fun `lists care that is due`() = runBlocking {
        reply("""{"data":[{"id":"h1","animalId":"a1","type":"vaccine","doneOn":"2026-06-01","nextDue":"2026-12-24","notes":null,"createdAt":"2026-06-01T00:00:00.000Z","animal":{"id":"a1","species":"duck","tag":null}}]}""")
        val care = (repository.getDueCare("f1", 14) as ApiResult.Success).data
        assertEquals(listOf(DueCare("h1", "a1", Species.DUCK, null, HealthType.VACCINE, "2026-12-24")), care)
        assertEquals("/api/v1/farms/f1/health-due?days=14", server.takeRequest().target)
    }

    @Test
    fun `saves health records and production logs`() = runBlocking {
        reply("""{"data":{"id":"h1","animalId":"a1","type":"checkup","doneOn":"2026-12-25","nextDue":null,"notes":null}}""")
        reply("""{"data":{"id":"p1","animalId":"a1","type":"milk","quantity":12.5,"unit":"L","loggedOn":"2026-12-25"}}""")

        repository.createHealthRecord("a1", HealthInput(HealthType.CHECKUP, "2026-12-25", null, null))
        val log = repository.updateProductionLog("p1", ProductionInput(ProductionType.MILK, 12.5, "L", "2026-12-25"))

        assertEquals(ProductionLog("p1", ProductionType.MILK, 12.5, "L", "2026-12-25"), (log as ApiResult.Success).data)
        server.takeRequest().let {
            assertEquals("POST /api/v1/animals/a1/health-records", "${it.method} ${it.target}")
            assertEquals("""{"type":"checkup","doneOn":"2026-12-25","nextDue":null,"notes":null}""", it.body?.utf8())
        }
        server.takeRequest().let {
            assertEquals("PATCH /api/v1/production-logs/p1", "${it.method} ${it.target}")
            assertEquals("""{"type":"milk","quantity":12.5,"unit":"L","loggedOn":"2026-12-25"}""", it.body?.utf8())
        }
    }

    @Test
    fun `deletes`() = runBlocking {
        repeat(3) { server.enqueue(MockResponse(code = 204)) }
        assertTrue(repository.deleteAnimal("a1") is ApiResult.Success)
        assertTrue(repository.deleteHealthRecord("h1") is ApiResult.Success)
        assertTrue(repository.deleteProductionLog("p1") is ApiResult.Success)
        assertEquals(
            listOf("/api/v1/animals/a1", "/api/v1/health-records/h1", "/api/v1/production-logs/p1"),
            List(3) { server.takeRequest().target },
        )
    }

    private fun reply(body: String) = server.enqueue(MockResponse(code = 200, body = body))

    private companion object
    {
        const val ANIMAL = """{"id":"a1","farmId":"f1","species":"chicken","breed":null,"tag":"Batch A","quantity":120,"sex":null,"bornOn":"2026-10-01","status":"active","createdAt":"2026-10-02T00:00:00.000Z","updatedAt":"2026-10-02T00:00:00.000Z"}"""
    }
}
