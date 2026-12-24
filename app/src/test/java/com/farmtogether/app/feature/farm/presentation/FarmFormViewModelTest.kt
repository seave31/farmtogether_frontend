package com.farmtogether.app.feature.farm.presentation

import androidx.lifecycle.SavedStateHandle
import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.farm.presentation.form.FarmFormViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Proxy

@OptIn(ExperimentalCoroutinesApi::class)
class FarmFormViewModelTest
{
    private val farm = Farm("f1", "Rice farm", "Takeo", 2.5, plotCount = 0, animalCount = 0)
    private val calls = mutableListOf<String>()
    private var saveResult: ApiResult<Farm> = ApiResult.Success(farm)

    /** Answers the calls the form makes and records the ones that save. */
    private val repository = Proxy.newProxyInstance(
        FarmRepository::class.java.classLoader, arrayOf(FarmRepository::class.java)
    ) { _, method, args ->
        when(method.name)
        {
            "getFarm"                  -> ApiResult.Success(farm)
            "createFarm", "updateFarm" -> saveResult.also { calls += method.name + args.dropLast(1) }
            else                       -> error("Unexpected ${method.name}")
        }
    } as FarmRepository

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `an invalid form is not sent`()
    {
        val viewModel = FarmFormViewModel(SavedStateHandle(), repository)
        viewModel.onAreaChange("abc")
        viewModel.save()

        with(viewModel.state.value) {
            assertNotNull(nameError)
            assertNotNull(provinceError)
            assertNotNull(areaError)
        }
        assertTrue(calls.isEmpty())
    }

    @Test
    fun `a new farm is created with trimmed values`()
    {
        val viewModel = FarmFormViewModel(SavedStateHandle(), repository)
        viewModel.onNameChange(" Rice farm ")
        viewModel.onProvinceChange("Takeo ")
        viewModel.save()

        assertEquals(listOf("createFarm[Rice farm, Takeo, null]"), calls)
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `editing fills in the farm and updates it`()
    {
        val viewModel = FarmFormViewModel(SavedStateHandle(mapOf("farmId" to "f1")), repository)
        assertEquals("2.5", viewModel.state.value.area)

        viewModel.onAreaChange("")
        viewModel.save()

        assertEquals(listOf("updateFarm[f1, Rice farm, Takeo, null]"), calls)
    }

    @Test
    fun `a refused save shows the field error and allows another try`()
    {
        saveResult = ApiResult.Error(400, ApiError(ApiError.VALIDATION_ERROR, fields = mapOf("name" to "Too long")))
        val viewModel = FarmFormViewModel(SavedStateHandle(mapOf("farmId" to "f1")), repository)
        viewModel.save()

        with(viewModel.state.value) {
            assertEquals("Too long", nameError?.en)
            assertFalse(isSaving || isSaved)
        }
    }
}
