package com.farmtogether.app.feature.reminder.data

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.network.combined
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import com.farmtogether.app.feature.reminder.domain.model.Reminder
import com.farmtogether.app.feature.reminder.domain.repository.ReminderRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** How far ahead care is saved, in days: the most the backend allows. */
private const val DAYS_AHEAD = 365

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val farmRepository: FarmRepository,
    private val livestockRepository: LivestockRepository,
    private val cropRepository: CropRepository,
    private val store: ReminderStore,
): ReminderRepository
{
    override suspend fun refresh(): ApiResult<Unit> = farmRepository.getFarms().andThen { farms ->
        val results = coroutineScope {
            farms.flatMap { farm -> listOf(async { getCare(farm.id) }, async { getHarvests(farm.id) }) }.awaitAll()
        }
        results.combined().andThen {
            store.save(it)
            ApiResult.Success(Unit)
        }
    }

    override suspend fun getSaved(): List<Reminder> = store.get()

    private suspend fun getCare(farmId: String): ApiResult<List<Reminder>> =
        livestockRepository.getDueCare(farmId, DAYS_AHEAD).andThen { all ->
            ApiResult.Success(all.map { Reminder.Care(it.dueOn, it.type, it.species, it.tag) })
        }

    private suspend fun getHarvests(farmId: String): ApiResult<List<Reminder>> =
        cropRepository.getGrowingPlantings(farmId).andThen { all ->
            ApiResult.Success(
                all.mapNotNull { planting ->
                    planting.harvestDue?.let {
                        Reminder.Harvest(it, planting.crop.nameEn, planting.crop.nameKm, planting.plotName)
                    }
                }
            )
        }
}
