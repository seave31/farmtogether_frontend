package com.farmtogether.app.feature.livestock.presentation

import androidx.lifecycle.SavedStateHandle
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.money.presentation.FakeFarms
import com.farmtogether.app.feature.money.presentation.farm
import com.farmtogether.app.feature.livestock.domain.model.AnimalInput
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.model.HealthInput
import com.farmtogether.app.feature.livestock.domain.model.HealthRecord
import com.farmtogether.app.feature.livestock.domain.model.HealthType
import com.farmtogether.app.feature.livestock.domain.model.ProductionInput
import com.farmtogether.app.feature.livestock.domain.model.ProductionType
import com.farmtogether.app.feature.livestock.domain.model.Species
import com.farmtogether.app.feature.livestock.presentation.animal.AnimalFormViewModel
import com.farmtogether.app.feature.livestock.presentation.components.age
import com.farmtogether.app.feature.livestock.presentation.components.dueText
import com.farmtogether.app.feature.livestock.presentation.detail.AnimalDetailViewModel
import com.farmtogether.app.feature.livestock.presentation.health.HealthFormViewModel
import com.farmtogether.app.feature.livestock.presentation.production.ProductionFormViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LivestockViewModelsTest
{
    private val livestock = FakeLivestockRepository()
    private val farms = FakeFarms(listOf(farm("f1"), farm("f2")))
    private val vaccine = HealthRecord("h1", HealthType.VACCINE, "2026-06-01", "2026-12-24", "Newcastle")

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun arguments(vararg values: Pair<String, Any?>) = SavedStateHandle(mapOf(*values))

    // ---------- Livestock tab ----------

    @Test
    fun `shows animals and care of the chosen farm`()
    {
        livestock.animals = listOf(animal("a"), animal("b", farmId = "f2"))
        livestock.care = mapOf("f2" to listOf(DueCare("h", "b", Species.CHICKEN, null, HealthType.VACCINE, "2026-12-26")))
        val viewModel = LivestockViewModel(farms, livestock).apply { load() }
        fun content() = (viewModel.state.value.content as UiState.Success).data

        assertEquals(listOf("a"), content().animals.map { it.id })
        assertTrue(content().care.isEmpty())

        viewModel.onFarmChange("f2")
        assertEquals(listOf("b"), content().animals.map { it.id })
        assertEquals(1, content().care.size)

        viewModel.onStatusChange(AnimalStatus.SOLD)
        assertTrue(content().animals.isEmpty())
    }

    @Test
    fun `a failed refresh keeps what is shown`()
    {
        livestock.animals = listOf(animal("a"))
        val viewModel = LivestockViewModel(farms, livestock).apply { load() }
        livestock.isOffline = true
        viewModel.load()
        assertTrue(viewModel.state.value.content is UiState.Success)
        viewModel.onFarmChange("f2")
        assertTrue(viewModel.state.value.content is UiState.Error)
    }

    // ---------- Animal ----------

    @Test
    fun `adds an animal with blanks left out`()
    {
        val viewModel = AnimalFormViewModel(arguments("farmId" to "f1"), livestock)
        viewModel.onQuantityChange("0")
        viewModel.save()
        assertTrue(viewModel.state.value.quantityError != null && livestock.changes.isEmpty())

        viewModel.onQuantityChange("50")
        viewModel.onTagChange(" ")
        viewModel.save()
        assertTrue(viewModel.state.value.isSaved)
        assertEquals(
            "create f1" to AnimalInput(Species.CHICKEN, null, null, 50, null, null, AnimalStatus.ACTIVE), livestock.changes.single()
        )
    }

    @Test
    fun `editing an animal keeps its other values`()
    {
        livestock.animals = listOf(animal("a"))
        val viewModel = AnimalFormViewModel(arguments("animalId" to "a"), livestock)
        viewModel.onStatusChange(AnimalStatus.SOLD)
        viewModel.save()
        assertEquals(
            "update a" to AnimalInput(Species.CHICKEN, "Local", "Batch a", 120, null, "2026-10-01", AnimalStatus.SOLD),
            livestock.changes.single(),
        )
    }

    @Test
    fun `shows and deletes an animal`()
    {
        livestock.animals = listOf(animal("a"))
        livestock.records = listOf(vaccine)
        val viewModel = AnimalDetailViewModel(arguments("animalId" to "a"), livestock).apply { load() }
        assertEquals(listOf(vaccine), (viewModel.state.value.content as UiState.Success).data.health)
        viewModel.delete()
        assertTrue(viewModel.state.value.isDeleted)
    }

    // ---------- Health ----------

    private fun healthForm(vararg values: Pair<String, Any?>) = HealthFormViewModel(arguments(*values), farms, livestock)

    @Test
    fun `marking care as done adds a record and clears the reminder`()
    {
        livestock.records = listOf(vaccine)
        val viewModel = healthForm("animalId" to "a", "recordId" to "h1", "isDone" to true)
        viewModel.save()
        assertTrue(viewModel.state.value.isFinished)
        assertEquals(
            listOf(
                "create a" to HealthInput(HealthType.VACCINE, today(), null, null),
                "update h1" to HealthInput(HealthType.VACCINE, "2026-06-01", null, "Newcastle"),
            ),
            livestock.changes,
        )
    }

    @Test
    fun `trying again after half of it failed doesn't add a second record`()
    {
        livestock.records = listOf(vaccine)
        livestock.failUpdates = true
        val viewModel = healthForm("animalId" to "a", "recordId" to "h1", "isDone" to true)
        viewModel.save()
        with(viewModel.state.value) { assertTrue(formError != null && ! isFinished && ! isBusy) }

        livestock.failUpdates = false
        viewModel.save()
        assertTrue(viewModel.state.value.isFinished)
        assertEquals(listOf("create a", "update h1"), livestock.changes.map { it.first })
    }

    @Test
    fun `editing a record changes only that record`()
    {
        livestock.records = listOf(vaccine)
        val viewModel = healthForm("animalId" to "a", "recordId" to "h1")
        viewModel.onNotesChange("")
        viewModel.save()
        assertEquals(
            listOf<Pair<String, Any?>>("update h1" to HealthInput(HealthType.VACCINE, "2026-06-01", "2026-12-24", null)),
            livestock.changes,
        )
    }

    @Test
    fun `from Home an animal of any farm has to be chosen`()
    {
        livestock.animals = listOf(animal("a"), animal("b", farmId = "f2"))
        val viewModel = healthForm()
        assertEquals(2, viewModel.state.value.animals.size)
        viewModel.save()
        assertTrue(viewModel.state.value.animalError != null)
        viewModel.onAnimalChange("b")
        viewModel.save()
        assertEquals("create b", livestock.changes.single().first)
    }

    @Test
    fun `without animals the form says to add them first`()
    {
        assertTrue(healthForm().state.value.loaded is UiState.Error)
    }

    @Test
    fun `the next time must be later`()
    {
        val viewModel = healthForm("animalId" to "a")
        viewModel.onNextDueChange(today())
        viewModel.save()
        assertTrue(viewModel.state.value.nextDueError != null && livestock.changes.isEmpty())
    }

    // ---------- Production ----------

    @Test
    fun `production uses the unit of its type`()
    {
        val viewModel = ProductionFormViewModel(arguments("animalId" to "a"), livestock)
        viewModel.save()
        assertTrue(viewModel.state.value.quantityError != null)
        viewModel.onTypeChange(ProductionType.MILK)
        viewModel.onQuantityChange("12.5")
        viewModel.save()
        assertEquals("create a" to ProductionInput(ProductionType.MILK, 12.5, "L", today()), livestock.changes.single())
    }

    @Test
    fun `a deleted log can't be edited`()
    {
        val viewModel = ProductionFormViewModel(arguments("animalId" to "a", "logId" to "gone"), livestock)
        assertTrue(viewModel.state.value.loaded is UiState.Error)
    }

    // ---------- Texts ----------

    @Test
    fun `says when care is due and how old animals are`()
    {
        assertEquals("Overdue by 3 days", dueText("2026-12-22", now = "2026-12-25"))
        assertEquals("Today", dueText("2026-12-25", now = "2026-12-25"))
        assertEquals("In 7 days", dueText("2027-01-01", now = "2026-12-25"))
        assertEquals("2 months", animal("a").age(now = "2026-12-05"))
    }
}
