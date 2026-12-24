package com.farmtogether.app.feature.farm.presentation.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

/** Creates or edits a farm. Also used by the farm setup screen after registering. */
@HiltViewModel
class FarmFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val farmRepository: FarmRepository,
): ViewModel()
{
    /** Argument of FarmFormRoute. Null for a new farm, and on the setup screen, whose route has no arguments. */
    private val farmId: String? = savedStateHandle["farmId"]

    private val _state = MutableStateFlow(FarmFormUiState(isEditing = farmId != null))
    val state: StateFlow<FarmFormUiState> = _state.asStateFlow()

    init
    {
        load()
    }

    fun onNameChange(value: String) = _state.update { it.copy(name = value, nameError = null, formError = null) }
    fun onProvinceChange(value: String) = _state.update { it.copy(province = value, provinceError = null, formError = null) }
    fun onAreaChange(value: String) = _state.update { it.copy(area = value, areaError = null, formError = null) }

    /** Fills in the farm being edited. */
    fun load()
    {
        if(farmId == null) return
        _state.update { it.copy(loaded = UiState.Loading) }
        viewModelScope.launch {
            farmRepository.getFarm(farmId)
                .onSuccess { farm ->
                    _state.update {
                        it.copy(
                            loaded = UiState.Success(Unit),
                            name = farm.name,
                            province = farm.province,
                            area = farm.areaHa?.let(::formatArea).orEmpty(),
                        )
                    }
                }
                .onFailure { failure -> _state.update { it.copy(loaded = UiState.Error(failure.toUiText())) } }
        }
    }

    fun save()
    {
        if(_state.value.isSaving) return

        val form = _state.value.let {
            it.copy(
                nameError = requiredError(it.name, UiText("Farm name is required", "សូមបញ្ចូលឈ្មោះកសិដ្ឋាន")),
                provinceError = requiredError(it.province, UiText("Province or city is required", "សូមបញ្ចូលខេត្ត ឬរាជធានី")),
                areaError = areaError(it.area),
                formError = null,
            )
        }
        if(listOf(form.nameError, form.provinceError, form.areaError).any { it != null })
        {
            _state.value = form
            return
        }

        _state.value = form.copy(isSaving = true)
        val name = form.name.trim()
        val province = form.province.trim()
        val area = parseArea(form.area)
        viewModelScope.launch {
            val result = if(farmId == null) farmRepository.createFarm(name, province, area)
            else farmRepository.updateFarm(farmId, name, province, area)

            result
                .onSuccess { _state.update { it.copy(isSaved = true) } }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            nameError = failure.fieldError("name"),
                            provinceError = failure.fieldError("province"),
                            areaError = failure.fieldError("areaHa"),
                            formError = failure.toUiText(),
                        )
                    }
                }
        }
    }
}
