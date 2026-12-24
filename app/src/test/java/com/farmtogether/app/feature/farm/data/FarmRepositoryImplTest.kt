package com.farmtogether.app.feature.farm.data

import com.farmtogether.app.core.di.ApiModule
import com.farmtogether.app.core.di.NetworkModule
import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.model.Plot
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

/** Checks requests and parsing against JSON in the backend's format. */
class FarmRepositoryImplTest
{
    private val server = MockWebServer()
    private lateinit var repository: FarmRepositoryImpl

    @Before
    fun setUp()
    {
        server.start()
        val retrofit = NetworkModule.provideRetrofit(
            server.url("/api/v1/").toString(), OkHttpClient(), NetworkModule.provideJson()
        )
        repository = FarmRepositoryImpl(ApiModule.provideFarmApi(retrofit))
    }

    @After
    fun tearDown() = server.close()

    @Test
    fun `lists farms, with or without an area`() = runBlocking {
        reply(200, """{"data":[$FARM,{"id":"f2","name":"Small","province":"Kampot","areaHa":null,"latitude":null,"longitude":null,"plotCount":0,"animalCount":0}]}""")

        val farms = (repository.getFarms() as ApiResult.Success).data

        assertEquals(Farm("f1", "Rice farm", "Takeo", 2.5, plotCount = 3, animalCount = 12), farms[0])
        assertEquals(null, farms[1].areaHa)
        assertRequest("GET", "/api/v1/farms")
    }

    @Test
    fun `creates a farm`() = runBlocking {
        reply(201, """{"data":$FARM}""")

        assertTrue(repository.createFarm("Rice farm", "Takeo", 2.5) is ApiResult.Success)

        assertRequest("POST", "/api/v1/farms", """{"name":"Rice farm","province":"Takeo","areaHa":2.5}""")
    }

    @Test
    fun `clearing optional values sends explicit nulls`() = runBlocking {
        reply(200, """{"data":$FARM}""")
        reply(200, """{"data":$PLOT}""")

        repository.updateFarm("f1", "Rice farm", "Takeo", null)
        repository.updatePlot("p1", "North field", null, null)

        assertRequest("PATCH", "/api/v1/farms/f1", """{"name":"Rice farm","province":"Takeo","areaHa":null}""")
        assertRequest("PATCH", "/api/v1/plots/p1", """{"name":"North field","areaHa":null,"soilType":null}""")
    }

    @Test
    fun `reads and creates plots under their farm`() = runBlocking {
        reply(200, """{"data":[$PLOT]}""")
        reply(200, """{"data":$PLOT}""")
        reply(201, """{"data":$PLOT}""")
        val expected = Plot("p1", "f1", "North field", 1.0, "Clay")

        assertEquals(listOf(expected), (repository.getPlots("f1") as ApiResult.Success).data)
        assertEquals(expected, (repository.getPlot("p1") as ApiResult.Success).data)
        repository.createPlot("f1", "North field", 1.0, "Clay")

        assertRequest("GET", "/api/v1/farms/f1/plots")
        assertRequest("GET", "/api/v1/plots/p1")
        assertRequest("POST", "/api/v1/farms/f1/plots", """{"name":"North field","areaHa":1.0,"soilType":"Clay"}""")
    }

    @Test
    fun `deletes a farm and a plot`() = runBlocking {
        repeat(2) { server.enqueue(MockResponse(code = 204)) }

        assertEquals(ApiResult.Success(Unit), repository.deleteFarm("f1"))
        assertEquals(ApiResult.Success(Unit), repository.deletePlot("p1"))

        assertRequest("DELETE", "/api/v1/farms/f1")
        assertRequest("DELETE", "/api/v1/plots/p1")
    }

    @Test
    fun `a farm that is gone is reported as not found`() = runBlocking {
        reply(404, """{"error":{"code":"NOT_FOUND","message":"Farm not found"}}""")

        assertEquals(ApiError.NOT_FOUND, (repository.getFarm("f1") as ApiResult.Error).error.code)
    }

    private fun reply(code: Int, body: String) = server.enqueue(MockResponse.Builder().code(code).body(body).build())

    private fun assertRequest(method: String, path: String, body: String? = null)
    {
        val request = server.takeRequest(5, TimeUnit.SECONDS) ?: error("No request was sent")
        assertEquals("$method $path", "${request.method} ${request.url.encodedPath}")
        if(body != null) assertEquals(body, request.body?.utf8())
    }

    private companion object
    {
        const val FARM = """{"id":"f1","name":"Rice farm","province":"Takeo","areaHa":2.5,"latitude":null,"longitude":null,"plotCount":3,"animalCount":12,"createdAt":"2026-12-20T00:00:00.000Z","updatedAt":"2026-12-20T00:00:00.000Z"}"""
        const val PLOT = """{"id":"p1","farmId":"f1","name":"North field","areaHa":1,"soilType":"Clay","createdAt":"2026-12-20T00:00:00.000Z","updatedAt":"2026-12-20T00:00:00.000Z"}"""
    }
}
