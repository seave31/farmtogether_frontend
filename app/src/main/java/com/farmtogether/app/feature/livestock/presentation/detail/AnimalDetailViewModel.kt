package com.farmtogether.app.feature.livestock.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.livestock.domain.model.Animal
import com.farmtogether.app.feature.livestock.domain.model.HealthRecord
import com.farmtogether.app.feature.livestock.domain.model.ProductionLog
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

data class AnimalWithHistory(
    val animal: Animal,
    val health: List<HealthRecord>,
    val production: List<ProductionLog>,
)

data class AnimalDetailUiState(
    val content: UiState<AnimalWithHistory> = UiState.Loading,
    val deleteError: UiText? = null,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
)

@HiltViewModel
class AnimalDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val livestockRepository: LivestockRepository,
): ViewModel()
{
    /** Argument of AnimalDetailRoute. */
    private val animalId: String = checkNotNull(savedStateHandle["animalId"])

    private val _state = MutableStateFlow(AnimalDetailUiState())
    val state: StateFlow<AnimalDetailUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    /** Called every time the screen is shown, so it also picks up changes made on other screens. */
    fun load()
    {
        val hasData = _state.value.content is UiState.Success
        if(! hasData) _state.update { it.copy(content = UiState.Loading) }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = loadContent()
            if(result is ApiResult.Success || ! hasData) _state.update { it.copy(content = result.toUiState()) }
        }
    }

    private suspend fun loadContent(): ApiResult<AnimalWithHistory> = coroutineScope {
        val animal = async { livestockRepository.getAnimal(animalId) }
        val health = async { livestockRepository.getHealthRecords(animalId) }
        val production = async { livestockRepository.getProductionLogs(animalId) }
        animal.await().andThen { found ->
            health.await().andThen { records ->
                production.await().andThen { ApiResult.Success(AnimalWithHistory(found, records, it)) }
            }
        }
    }

    fun delete()
    {
        if(_state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true, deleteError = null) }
        viewModelScope.launch {
            livestockRepository.deleteAnimal(animalId)
                .onSuccess { _state.update { it.copy(isDeleted = true) } }
                .onFailure { failure -> _state.update { it.copy(isDeleting = false, deleteError = failure.toUiText()) } }
        }
    }
}
