package com.farmtogether.app.feature.crop.presentation.harvest

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.amountToInput
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.parseAmount
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.core.util.today
import com.farmtogether.app.feature.crop.domain.model.HarvestInput
import com.farmtogether.app.feature.crop.domain.model.HarvestUnit
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The database holds amounts below this. */
private const val QUANTITY_LIMIT = 10_000_000_000.0

data class HarvestFormUiState(
    val loaded: UiState<Unit> = UiState.Success(Unit),
    val isEditing: Boolean = false,
    val quantity: String = "",
    val unit: HarvestUnit = HarvestUnit.KG,
    val harvestedOn: String = today(),
    val quantityError: UiText? = null,
    val harvestedOnError: UiText? = null,
    val formError: UiText? = null,
    /** Saving or deleting. */
    val isBusy: Boolean = false,
    /** Saved or deleted. */
    val isFinished: Boolean = false,
)

/** Adds, edits or deletes a harvest. */
@HiltViewModel
class HarvestFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cropRepository: CropRepository,
): ViewModel()
{
    /** Arguments of HarvestFormRoute. */
    private val plantingId: String = checkNotNull(savedStateHandle["plantingId"])
    private val harvestId: String? = savedStateHandle["harvestId"]

    private val _state = MutableStateFlow(HarvestFormUiState(isEditing = harvestId != null))
    val state: StateFlow<HarvestFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onQuantityChange(value: String) = _state.update { it.copy(quantity = value, quantityError = null, formError = null) }
    fun onUnitChange(unit: HarvestUnit) = _state.update { it.copy(unit = unit, formError = null) }
    fun onHarvestedOnChange(date: String) = _state.update { it.copy(harvestedOn = date, harvestedOnError = null, formError = null) }

    /** Fills in the harvest being edited. The backend has no call for a single one. */
    fun load()
    {
        if(harvestId == null) return
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            cropRepository.getPlanting(plantingId)
                .andThen { history ->
                    history.harvests.find { it.id == harvestId }?.let { ApiResult.Success(it) }
                        ?: ApiResult.Error(404, ApiError(ApiError.NOT_FOUND))
                }
                .onSuccess { harvest ->
                    _state.update {
                        it.copy(
                            loaded = UiState.Success(Unit),
                            quantity = amountToInput(harvest.quantity),
                            unit = harvest.unit,
                            harvestedOn = harvest.harvestedOn,
                        )
                    }
                }
                .onFailure { failure -> _state.update { it.copy(loaded = UiState.Error(failure.toUiText())) } }
        }
    }

    fun save()
    {
        val form = _state.value
        if(form.isBusy) return

        val quantity = parseAmount(form.quantity)?.takeIf { it < QUANTITY_LIMIT }
        if(quantity == null)
        {
            _state.update { it.copy(quantityError = UiText("Enter a number, for example 12.5", "សូមបញ្ចូលចំនួន ឧទាហរណ៍ 12.5")) }
            return
        }

        _state.update { it.copy(isBusy = true, formError = null) }
        val input = HarvestInput(form.harvestedOn, quantity, form.unit)
        viewModelScope.launch {
            val result = if(harvestId == null) cropRepository.createHarvest(plantingId, input)
            else cropRepository.updateHarvest(harvestId, input)

            result
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isBusy = false,
                            quantityError = failure.fieldError("quantity"),
                            harvestedOnError = failure.fieldError("harvestedOn"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }

    fun delete()
    {
        if(harvestId == null || _state.value.isBusy) return
        _state.update { it.copy(isBusy = true, formError = null) }
        viewModelScope.launch {
            cropRepository.deleteHarvest(harvestId)
                .onSuccess { _state.update { it.copy(isFinished = true) } }
                .onFailure { failure -> _state.update { it.copy(isBusy = false, formError = failure.toUiText()) } }
        }
    }
}
