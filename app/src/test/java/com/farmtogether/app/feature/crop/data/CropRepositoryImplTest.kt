package com.farmtogether.app.feature.crop.data

import com.farmtogether.app.core.di.ApiModule
import com.farmtogether.app.core.di.NetworkModule
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.crop.domain.model.ActivityInput
import com.farmtogether.app.feature.crop.domain.model.ActivityType
import com.farmtogether.app.feature.crop.domain.model.Crop
import com.farmtogether.app.feature.crop.domain.model.CropActivity
import com.farmtogether.app.feature.crop.domain.model.CropCategory
import com.farmtogether.app.feature.crop.domain.model.HarvestInput
import com.farmtogether.app.feature.crop.domain.model.HarvestUnit
import com.farmtogether.app.feature.crop.domain.model.Planting
import com.farmtogether.app.feature.crop.domain.model.PlantingInput
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus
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
class CropRepositoryImplTest
{
    private val server = MockWebServer()
    private lateinit var repository: CropRepositoryImpl

    @Before
    fun setUp()
    {
        server.start()
        val retrofit = NetworkModule.provideRetrofit(
            server.url("/api/v1/").toString(), OkHttpClient(), NetworkModule.provideJson()
        )
        repository = CropRepositoryImpl(ApiModule.provideCropApi(retrofit))
    }

    @After
    fun tearDown() = server.close()

    @Test
    fun `lists the crops to choose from`() = runBlocking {
        reply("""{"data":[$RICE,{"id":"c2","nameEn":"Mango","nameKm":"ស្វាយ","category":"fruit","growDays":null}]}""")
        val crops = (repository.getCrops() as ApiResult.Success).data
        assertEquals(listOf(rice, Crop("c2", "Mango", "ស្វាយ", CropCategory.FRUIT, null)), crops)
    }

    @Test
    fun `lists the plantings of one plot`() = runBlocking {
        reply("""{"data":[$PLANTING}]}""")
        val plantings = (repository.getPlantings("f1", "p1") as ApiResult.Success).data
        assertEquals(planting, plantings.single())
        assertEquals("/api/v1/farms/f1/plantings?plotId=p1", server.takeRequest().target)

        reply("""{"data":[]}""")
        repository.getGrowingPlantings("f1")
        assertEquals("/api/v1/farms/f1/plantings?status=growing", server.takeRequest().target)
    }

    @Test
    fun `reads a planting with its history`() = runBlocking {
        reply("""{"data":$PLANTING,"activities":[{"id":"a1","plantingId":"g1","type":"fertilize","doneOn":"2026-12-10","notes":null,"createdAt":"2026-12-10T00:00:00.000Z"}],"harvests":[{"id":"h1","plantingId":"g1","harvestedOn":"2026-12-20","quantity":1.5,"unit":"ton","createdAt":"2026-12-20T00:00:00.000Z"},{"id":"h2","plantingId":"g1","harvestedOn":"2026-12-19","quantity":20,"unit":"kg","createdAt":"2026-12-19T00:00:00.000Z"}],"money":[]}}""")
        val history = (repository.getPlanting("g1") as ApiResult.Success).data
        assertEquals(planting, history.planting)
        assertEquals(listOf(CropActivity("a1", ActivityType.FERTILIZE, "2026-12-10", null)), history.activities)
        assertEquals(1520.0, history.harvestedKg, 0.0)
    }

    @Test
    fun `sends an empty harvest date as null so it isn't worked out or kept`() = runBlocking {
        repeat(2) { reply("""{"data":$PLANTING}}""") }
        val input = PlantingInput("c1", "2026-12-01", null, PlantingStatus.GROWING)
        repository.createPlanting("p1", input)
        repository.updatePlanting("g1", input)

        val requests = List(2) { server.takeRequest() }
        assertEquals(
            listOf("POST /api/v1/plots/p1/plantings", "PATCH /api/v1/plantings/g1"), requests.map { "${it.method} ${it.target}" }
        )
        requests.forEach {
            assertEquals("""{"cropId":"c1","plantedOn":"2026-12-01","harvestDue":null,"status":"growing"}""", it.body?.utf8())
        }
    }

    @Test
    fun `saves activities and harvests`() = runBlocking {
        reply("""{"data":{"id":"a1","plantingId":"g1","type":"water","doneOn":"2026-12-25","notes":null}}""")
        reply("""{"data":{"id":"h1","plantingId":"g1","harvestedOn":"2026-12-25","quantity":12.5,"unit":"kg"}}""")
        repository.createActivity("g1", ActivityInput(ActivityType.WATER, "2026-12-25", null))
        repository.updateHarvest("h1", HarvestInput("2026-12-25", 12.5, HarvestUnit.KG))

        server.takeRequest().let {
            assertEquals("POST /api/v1/plantings/g1/activities", "${it.method} ${it.target}")
            assertEquals("""{"type":"water","doneOn":"2026-12-25","notes":null}""", it.body?.utf8())
        }
        server.takeRequest().let {
            assertEquals("PATCH /api/v1/harvests/h1", "${it.method} ${it.target}")
            assertEquals("""{"harvestedOn":"2026-12-25","quantity":12.5,"unit":"kg"}""", it.body?.utf8())
        }
    }

    @Test
    fun `deletes`() = runBlocking {
        repeat(3) { server.enqueue(MockResponse(code = 204)) }
        assertTrue(repository.deletePlanting("g1") is ApiResult.Success)
        assertTrue(repository.deleteActivity("a1") is ApiResult.Success)
        assertTrue(repository.deleteHarvest("h1") is ApiResult.Success)
        assertEquals(
            listOf("/api/v1/plantings/g1", "/api/v1/activities/a1", "/api/v1/harvests/h1"), List(3) { server.takeRequest().target }
        )
    }

    private fun reply(body: String) = server.enqueue(MockResponse(code = 200, body = body))

    private val rice = Crop("c1", "Rice", "ស្រូវ", CropCategory.RICE, 120)
    private val planting = Planting("g1", "North field", rice, "2026-12-01", "2027-03-31", PlantingStatus.GROWING)

    private companion object
    {
        const val RICE = """{"id":"c1","nameEn":"Rice","nameKm":"ស្រូវ","category":"rice","growDays":120}"""

        /** Left open at the end, so that tests can add fields. */
        const val PLANTING = """{"id":"g1","plot":{"id":"p1","name":"North field","farmId":"f1"},"crop":$RICE,"plantedOn":"2026-12-01","harvestDue":"2027-03-31","status":"growing","createdAt":"2026-12-01T00:00:00.000Z","updatedAt":"2026-12-01T00:00:00.000Z""""
    }
}
