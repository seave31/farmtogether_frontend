package com.farmtogether.app.feature.farm.presentation.plot

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.farmtogether.app.core.navigation.PlotFormRoute
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.fieldError
import com.farmtogether.app.core.util.formatArea
import com.farmtogether.app.core.util.parseArea
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.farm.presentation.components.areaError
import com.farmtogether.app.feature.farm.presentation.components.requiredError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlotFormUiState(
    /** Success straight away for a new plot; for an existing one, once its values are filled in. */
    val loaded: UiState<Unit> = UiState.Success(Unit),
    val isEditing: Boolean = false,
    val name: String = "",
    val area: String = "",
    val soilType: String = "",
    val nameError: UiText? = null,
    val areaError: UiText? = null,
    val soilTypeError: UiText? = null,
    val formError: UiText? = null,
    /** Saving or deleting. */
    val isBusy: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
)

/** Creates, edits or deletes a plot. */
@HiltViewModel
class PlotFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val farmRepository: FarmRepository,
): ViewModel()
{
    private val route = savedStateHandle.toRoute<PlotFormRoute>()
    private val plotId = route.plotId

    private val _state = MutableStateFlow(PlotFormUiState(isEditing = plotId != null))
    val state: StateFlow<PlotFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onNameChange(value: String) = _state.update { it.copy(name = value, nameError = null, formError = null) }
    fun onAreaChange(value: String) = _state.update { it.copy(area = value, areaError = null, formError = null) }
    fun onSoilTypeChange(value: String) = _state.update { it.copy(soilType = value, soilTypeError = null, formError = null) }

    /** Fills in the plot being edited. */
    fun load()
    {
        if(plotId == null) return
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            farmRepository.getPlot(plotId)
                .onSuccess { plot ->
                    _state.update {
                        it.copy(
                            loaded = UiState.Success(Unit),
                            name = plot.name,
                            area = plot.areaHa?.let(::formatArea).orEmpty(),
                            soilType = plot.soilType.orEmpty(),
                        )
                    }
                }
                .onFailure { failure -> _state.update { it.copy(loaded = UiState.Error(failure.toUiText())) } }
        }
    }

    fun save()
    {
        if(_state.value.isBusy) return

        val form = _state.value.let {
            it.copy(
                nameError = requiredError(it.name, UiText("Plot name is required", "សូមបញ្ចូលឈ្មោះដីឡូត៍")),
                areaError = areaError(it.area),
                formError = null,
            )
        }
        if(form.nameError != null || form.areaError != null)
        {
            _state.value = form
            return
        }

        _state.value = form.copy(isBusy = true)
        val name = form.name.trim()
        val area = parseArea(form.area)
        val soilType = form.soilType.trim().ifEmpty { null }
        viewModelScope.launch {
            val result = if(plotId == null) farmRepository.createPlot(route.farmId, name, area, soilType)
            else farmRepository.updatePlot(plotId, name, area, soilType)

            result
                .onSuccess { _state.update { it.copy(isSaved = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isBusy = false,
                            nameError = failure.fieldError("name"),
                            areaError = failure.fieldError("areaHa"),
                            soilTypeError = failure.fieldError("soilType"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }

    fun delete()
    {
        if(plotId == null || _state.value.isBusy) return
        _state.update { it.copy(isBusy = true, formError = null) }
        viewModelScope.launch {
            farmRepository.deletePlot(plotId)
                .onSuccess { _state.update { it.copy(isDeleted = true) } }
                .onFailure { failure -> _state.update { it.copy(isBusy = false, formError = failure.toUiText()) } }
        }
    }
}
