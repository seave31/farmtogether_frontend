package com.farmtogether.app.feature.reminder

import androidx.compose.runtime.getValue
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.farmtogether.app.core.datastore.TokenStore
import com.farmtogether.app.core.di.NetworkModule
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.crop.presentation.FakeCropRepository
import com.farmtogether.app.feature.crop.presentation.planting
import com.farmtogether.app.feature.livestock.presentation.FakeLivestockRepository
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.model.HealthType
import com.farmtogether.app.feature.livestock.domain.model.Species
import com.farmtogether.app.feature.money.presentation.FakeFarms
import com.farmtogether.app.feature.money.presentation.components.format
import com.farmtogether.app.feature.money.presentation.farm
import com.farmtogether.app.feature.reminder.data.ReminderRepositoryImpl
import com.farmtogether.app.feature.reminder.data.ReminderStore
import com.farmtogether.app.feature.reminder.domain.model.Reminder
import com.farmtogether.app.feature.reminder.domain.model.dueOn
import com.farmtogether.app.feature.reminder.presentation.ReminderText
import com.farmtogether.app.feature.reminder.presentation.nextReminderTime
import com.farmtogether.app.feature.reminder.presentation.reminderText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.create

class ReminderTest
{
    @get:Rule
    val folder = TemporaryFolder()

    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dataStore by lazy {
        PreferenceDataStoreFactory.create(scope = storeScope) { folder.newFolder().resolve("test.preferences_pb") }
    }
    private val tokens by lazy { TokenStore(dataStore) }
    private val livestock = FakeLivestockRepository()
    private val crops = FakeCropRepository()
    private val repository by lazy {
        ReminderRepositoryImpl(
            FakeFarms(listOf(farm("f1"), farm("f2"))), livestock, crops, ReminderStore(dataStore, NetworkModule.provideJson())
        )
    }

    private val vaccine = Reminder.Care("2026-12-25", HealthType.VACCINE, Species.CHICKEN, "Batch A")
    private val checkup = Reminder.Care("2026-12-22", HealthType.CHECKUP, Species.PIG, null)
    private val harvest = Reminder.Harvest("2027-03-31", "Rice", "ស្រូវ", "North field")

    @After
    fun tearDown() = storeScope.cancel()

    @Test
    fun `saves care and harvests, and keeps them while offline`() = runBlocking {
        tokens.saveTokens("access", "refresh")
        livestock.care = mapOf("f2" to listOf(DueCare("h", "a", Species.CHICKEN, "Batch A", HealthType.VACCINE, "2026-12-25")))
        crops.plantings = listOf(
            planting("g"), planting("no date").copy(harvestDue = null), planting("old", status = PlantingStatus.HARVESTED)
        )
        assertTrue(repository.refresh() is ApiResult.Success)
        // The fake returns the same crops for both farms
        assertEquals(setOf(vaccine, harvest), repository.getSaved().toSet())
        assertEquals(3, repository.getSaved().size)

        livestock.isOffline = true
        crops.plantings = emptyList()
        assertTrue(repository.refresh() is ApiResult.NetworkError)
        assertEquals(3, repository.getSaved().size)
    }

    @Test
    fun `signing out removes them, also when they were still loading`() = runBlocking {
        crops.plantings = listOf(planting("g"))
        tokens.saveTokens("access", "refresh")
        repository.refresh()
        tokens.clear()
        assertTrue(repository.getSaved().isEmpty())
        repository.refresh()
        assertTrue(repository.getSaved().isEmpty())
    }

    @Test
    fun `reminds on the day itself and for a week after`()
    {
        val all = listOf(vaccine, checkup, harvest)
        assertTrue(all.dueOn("2026-12-21").isEmpty())
        assertEquals(listOf(checkup, vaccine), all.dueOn("2026-12-25"))
        assertEquals(listOf(vaccine), all.dueOn("2027-01-01"))
        assertTrue(all.dueOn("2027-01-02").isEmpty())
    }

    @Test
    fun `names a single reminder and lists several`()
    {
        assertEquals(ReminderText("Vaccine · Batch A", "Today", emptyList()), reminderText(listOf(vaccine), "2026-12-25"))
        val several = reminderText(listOf(checkup, harvest), "2027-03-31")
        assertEquals("2 things to do", several.title)
        assertEquals("Harvest · Rice (North field) – Today", several.lines.last())
    }

    @Test
    fun `runs at seven, today or tomorrow`()
    {
        fun next(hour: Int, minute: Int): String
        {
            val now = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 31, hour, minute, 30) }
            return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(nextReminderTime(now))
        }
        assertEquals("2026-12-31 07:00:00", next(6, 59))
        assertEquals("2027-01-01 07:00:00", next(7, 0))
        assertEquals("2027-01-01 07:00:00", next(20, 15))
    }
}
