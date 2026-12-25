package com.farmtogether.app.feature.crop.presentation.planting

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.crop.domain.model.PlantingHistory
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlantingDetailUiState(
    val content: UiState<PlantingHistory> = UiState.Loading,
    val deleteError: UiText? = null,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
)

@HiltViewModel
class PlantingDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cropRepository: CropRepository,
): ViewModel()
{
    /** Argument of PlantingDetailRoute. */
    private val plantingId: String = checkNotNull(savedStateHandle["plantingId"])

    private val _state = MutableStateFlow(PlantingDetailUiState())
    val state: StateFlow<PlantingDetailUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    /** Called every time the screen is shown, so it also picks up changes made on other screens. */
    fun load()
    {
        val hasData = _state.value.content is UiState.Success
        if(! hasData) _state.update { it.copy(content = UiState.Loading) }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = cropRepository.getPlanting(plantingId)
            if(result is ApiResult.Success || ! hasData) _state.update { it.copy(content = result.toUiState()) }
        }
    }

    fun delete()
    {
        if(_state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true, deleteError = null) }
        viewModelScope.launch {
            cropRepository.deletePlanting(plantingId)
                .onSuccess { _state.update { it.copy(isDeleted = true) } }
                .onFailure { failure -> _state.update { it.copy(isDeleting = false, deleteError = failure.toUiText()) } }
        }
    }
}
