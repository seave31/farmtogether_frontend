package com.farmtogether.app.feature.crop.presentation

import androidx.lifecycle.SavedStateHandle
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.crop.domain.model.ActivityInput
import com.farmtogether.app.feature.crop.domain.model.ActivityType
import com.farmtogether.app.feature.crop.domain.model.CropActivity
import com.farmtogether.app.feature.crop.domain.model.Harvest
import com.farmtogether.app.feature.crop.domain.model.HarvestInput
import com.farmtogether.app.feature.crop.domain.model.HarvestUnit
import com.farmtogether.app.feature.crop.domain.model.PlantingInput
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus
import com.farmtogether.app.feature.crop.presentation.activity.ActivityFormViewModel
import com.farmtogether.app.feature.crop.presentation.components.summary
import com.farmtogether.app.feature.crop.presentation.harvest.HarvestFormViewModel
import com.farmtogether.app.feature.crop.presentation.list.CropListViewModel
import com.farmtogether.app.feature.crop.presentation.planting.PlantingDetailViewModel
import com.farmtogether.app.feature.crop.presentation.planting.PlantingFormViewModel
import com.farmtogether.app.feature.money.presentation.FakeFarms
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
class CropViewModelsTest
{
    private val crops = FakeCropRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun arguments(vararg values: Pair<String, Any?>) = SavedStateHandle(mapOf(*values))

    // ---------- Plot ----------

    @Test
    fun `shows the plot with growing crops first and keeps it when a refresh fails`()
    {
        crops.plantings = listOf(planting("old", status = PlantingStatus.HARVESTED), planting("now"))
        val viewModel = CropListViewModel(arguments("farmId" to "f1", "plotId" to "p1"), FakeFarms(emptyList()), crops)
        viewModel.load()
        fun content() = (viewModel.state.value as UiState.Success).data
        assertEquals("North field", content().plot.name)
        assertEquals(listOf("now", "old"), content().plantings.map { it.id })

        crops.isOffline = true
        viewModel.load()
        assertEquals(2, content().plantings.size)
    }

    // ---------- Planting ----------

    @Test
    fun `works out the harvest date until the user sets one`()
    {
        val viewModel = PlantingFormViewModel(arguments("plotId" to "p1"), crops)
        val harvestDue = { viewModel.state.value.harvestDue }

        viewModel.onPlantedOnChange("2026-12-01")
        viewModel.onCropChange("rice")
        assertEquals("2027-03-31", harvestDue())
        viewModel.onCropChange("cucumber")
        assertEquals("2027-01-20", harvestDue())
        viewModel.onCropChange("mango")
        assertNull(harvestDue())

        viewModel.onCropChange("rice")
        viewModel.onHarvestDueChange("2027-04-15")
        viewModel.onPlantedOnChange("2026-12-05")
        assertEquals("2027-04-15", harvestDue())

        viewModel.save()
        assertTrue(viewModel.state.value.isSaved)
        assertEquals("create p1" to PlantingInput("rice", "2026-12-05", "2027-04-15", PlantingStatus.GROWING), crops.changes.single())
    }

    @Test
    fun `needs a crop and a harvest date after planting`()
    {
        val viewModel = PlantingFormViewModel(arguments("plotId" to "p1"), crops)
        viewModel.onPlantedOnChange("2026-12-10")
        viewModel.onHarvestDueChange("2026-12-09")
        viewModel.save()
        with(viewModel.state.value) { assertTrue(cropError != null && harvestDueError != null) }
        assertTrue(crops.changes.isEmpty())
    }

    @Test
    fun `editing a planting keeps its other values`()
    {
        crops.plantings = listOf(planting("g1"))
        val viewModel = PlantingFormViewModel(arguments("plantingId" to "g1"), crops)
        viewModel.onStatusChange(PlantingStatus.HARVESTED)
        viewModel.save()
        assertEquals("update g1" to PlantingInput("rice", "2026-12-01", "2027-03-31", PlantingStatus.HARVESTED), crops.changes.single())
    }

    @Test
    fun `shows and deletes a planting`()
    {
        crops.plantings = listOf(planting("g1"))
        val viewModel = PlantingDetailViewModel(arguments("plantingId" to "g1"), crops).apply { load() }
        assertTrue(viewModel.state.value.content is UiState.Success)
        crops.isOffline = true
        viewModel.delete()
        with(viewModel.state.value) { assertTrue(deleteError != null && ! isDeleting && ! isDeleted) }
        crops.isOffline = false
        viewModel.delete()
        assertTrue(viewModel.state.value.isDeleted)
    }

    // ---------- Activities and harvests ----------

    @Test
    fun `adds and edits an activity`()
    {
        crops.plantings = listOf(planting("g1"))
        crops.activities = listOf(CropActivity("a1", ActivityType.SPRAY, "2026-12-10", "Neem"))
        ActivityFormViewModel(arguments("plantingId" to "g1"), crops).save()
        ActivityFormViewModel(arguments("plantingId" to "g1", "activityId" to "a1"), crops).apply { onNotesChange(" ") }.save()
        assertEquals(
            listOf<Pair<String, Any?>>(
                "create g1" to ActivityInput(ActivityType.WATER, today(), null),
                "update a1" to ActivityInput(ActivityType.SPRAY, "2026-12-10", null),
            ),
            crops.changes,
        )
        val gone = ActivityFormViewModel(arguments("plantingId" to "g1", "activityId" to "gone"), crops)
        assertTrue(gone.state.value.loaded is UiState.Error)
    }

    @Test
    fun `adds, edits and deletes a harvest`()
    {
        crops.plantings = listOf(planting("g1"))
        crops.harvests = listOf(Harvest("h1", "2026-12-20", 1.5, HarvestUnit.TON))
        val new = HarvestFormViewModel(arguments("plantingId" to "g1"), crops)
        new.save()
        assertTrue(new.state.value.quantityError != null)
        new.onQuantityChange("1,200")
        new.save()

        fun edit() = HarvestFormViewModel(arguments("plantingId" to "g1", "harvestId" to "h1"), crops)
        assertEquals("1.5", edit().state.value.quantity)
        edit().save()
        edit().delete()
        assertEquals(
            listOf<Pair<String, Any?>>(
                "create g1" to HarvestInput(today(), 1200.0, HarvestUnit.KG),
                "update h1" to HarvestInput("2026-12-20", 1.5, HarvestUnit.TON),
                "delete h1" to null,
            ),
            crops.changes,
        )
    }

    @Test
    fun `says when the harvest is due`()
    {
        assertEquals("Harvest: in 6 days", planting("g1").summary(now = "2027-03-25"))
        assertEquals("Harvested", planting("g1", status = PlantingStatus.HARVESTED).summary())
    }
}
