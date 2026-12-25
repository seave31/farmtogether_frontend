package com.farmtogether.app.feature.livestock.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.AnimalStatus
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** How far ahead care is shown, in days. */
const val CARE_DAYS = 14

data class LivestockUiState(
    val farms: List<Farm> = emptyList(),
    /** The farm whose animals are shown; null until loaded, and when there are no farms. */
    val farmId: String? = null,
    val status: AnimalStatus = AnimalStatus.ACTIVE,
    val content: UiState<LivestockContent> = UiState.Loading,
)

data class LivestockContent(val care: List<DueCare> = emptyList(), val animals: List<Animal> = emptyList())

@HiltViewModel
class LivestockViewModel @Inject constructor(
    private val farmRepository: FarmRepository,
    private val livestockRepository: LivestockRepository,
): ViewModel()
{
    private val _state = MutableStateFlow(LivestockUiState())
    val state: StateFlow<LivestockUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    fun onFarmChange(farmId: String) = show { it.copy(farmId = farmId) }
    fun onStatusChange(status: AnimalStatus) = show { it.copy(status = status) }

    private fun show(change: (LivestockUiState) -> LivestockUiState)
    {
        val changed = change(_state.value)
        if(changed == _state.value) return
        _state.value = changed.copy(content = UiState.Loading)
        load()
    }

    /** Called every time the screen is shown, so it also picks up changes made on other screens. */
    fun load()
    {
        val hasData = _state.value.content is UiState.Success
        if(! hasData) _state.update { it.copy(content = UiState.Loading) }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = farmRepository.getFarms().andThen { loadContent(it) }
            // Keep showing what is there when only the refresh failed
            if(result is ApiResult.Success || ! hasData) _state.update { it.copy(content = result.toUiState()) }
        }
    }

    private suspend fun loadContent(farms: List<Farm>): ApiResult<LivestockContent>
    {
        // The chosen farm may have been deleted in the meantime
        val farmId = (farms.find { it.id == _state.value.farmId } ?: farms.firstOrNull())?.id
        _state.update { it.copy(farms = farms, farmId = farmId) }
        if(farmId == null) return ApiResult.Success(LivestockContent())

        return coroutineScope {
            val care = async { livestockRepository.getDueCare(farmId, CARE_DAYS) }
            val animals = async { livestockRepository.getAnimals(farmId, _state.value.status) }
            care.await().andThen { due ->
                animals.await().andThen { ApiResult.Success(LivestockContent(due, it)) }
            }
        }
    }
}
