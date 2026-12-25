package com.farmtogether.app.feature.crop.presentation.planting

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.daysAfter
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.crop.domain.model.Crop
import com.farmtogether.app.feature.crop.domain.model.PlantingInput
import com.farmtogether.app.feature.crop.domain.model.PlantingStatus
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlantingFormUiState(
    val loaded: UiState<Unit> = UiState.Loading,
    val isEditing: Boolean = false,
    val crops: List<Crop> = emptyList(),
    val cropId: String? = null,
    val plantedOn: String = today(),
    val harvestDue: String? = null,
    val status: PlantingStatus = PlantingStatus.GROWING,
    val cropError: UiText? = null,
    val plantedOnError: UiText? = null,
    val harvestDueError: UiText? = null,
    val formError: UiText? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
)
{
    /** The harvest date the crop's growing days lead to; null when the crop has none. */
    val expectedHarvest: String? get() = crops.find { it.id == cropId }?.growDays?.let { daysAfter(plantedOn, it) }
}

/** Plants a crop, or edits a planting. The harvest date is worked out until the user sets another one. */
@HiltViewModel
class PlantingFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cropRepository: CropRepository,
): ViewModel()
{
    /** Arguments of PlantingFormRoute; one of them is always set. */
    private val plotId: String? = savedStateHandle["plotId"]
    private val plantingId: String? = savedStateHandle["plantingId"]

    private val _state = MutableStateFlow(PlantingFormUiState(isEditing = plantingId != null))
    val state: StateFlow<PlantingFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onCropChange(cropId: String) = changeAndExpect { it.copy(cropId = cropId, cropError = null) }
    fun onPlantedOnChange(date: String) = changeAndExpect { it.copy(plantedOn = date, plantedOnError = null) }
    fun onHarvestDueChange(date: String?) = _state.update { it.copy(harvestDue = date, harvestDueError = null, formError = null) }
    fun onStatusChange(status: PlantingStatus) = _state.update { it.copy(status = status, formError = null) }

    /** Moves the harvest date along, unless the user chose it. */
    private fun changeAndExpect(change: (PlantingFormUiState) -> PlantingFormUiState) = _state.update { old ->
        val new = change(old).copy(harvestDueError = null, formError = null)
        if(old.harvestDue == old.expectedHarvest) new.copy(harvestDue = new.expectedHarvest) else new
    }

    fun load()
    {
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            val result: ApiResult<Unit> = cropRepository.getCrops().andThen { crops ->
                _state.update { it.copy(crops = crops) }
                if(plantingId == null) ApiResult.Success(Unit) else loadPlanting(plantingId)
            }
            _state.update { it.copy(loaded = result.toUiState()) }
        }
    }

    private suspend fun loadPlanting(plantingId: String): ApiResult<Unit> =
        cropRepository.getPlanting(plantingId).andThen { history ->
            val planting = history.planting
            _state.update {
                it.copy(
                    cropId = planting.crop.id,
                    plantedOn = planting.plantedOn,
                    harvestDue = planting.harvestDue,
                    status = planting.status,
                )
            }
            ApiResult.Success(Unit)
        }

    fun save()
    {
        if(_state.value.isSaving) return

        val form = _state.value.let {
            it.copy(
                cropError = if(it.cropId == null) UiText("Choose a crop", "សូមជ្រើសរើសដំណាំ") else null,
                harvestDueError = if(it.harvestDue != null && it.harvestDue < it.plantedOn) UiText("Can't be before planting", "មិនអាចមុនថ្ងៃដាំបានទេ") else null,
                formError = null,
            )
        }
        if(form.cropId == null || form.harvestDueError != null)
        {
            _state.value = form
            return
        }

        _state.value = form.copy(isSaving = true)
        val input = PlantingInput(form.cropId, form.plantedOn, form.harvestDue, form.status)
        viewModelScope.launch {
            val result = if(plantingId == null) cropRepository.createPlanting(checkNotNull(plotId), input)
            else cropRepository.updatePlanting(plantingId, input)

            result
                .onSuccess { _state.update { it.copy(isSaved = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            cropError = failure.fieldError("cropId"),
                            plantedOnError = failure.fieldError("plantedOn"),
                            harvestDueError = failure.fieldError("harvestDue"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }
}
