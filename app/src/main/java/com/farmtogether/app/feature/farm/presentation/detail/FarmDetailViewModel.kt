package com.farmtogether.app.feature.farm.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.farmtogether.app.core.navigation.FarmDetailRoute
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.map
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.model.Plot
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FarmWithPlots(val farm: Farm, val plots: List<Plot>)

data class FarmDetailUiState(
    val content: UiState<FarmWithPlots> = UiState.Loading,
    val deleteError: UiText? = null,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
)

@HiltViewModel
class FarmDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val farmRepository: FarmRepository,
): ViewModel()
{
    private val farmId = savedStateHandle.toRoute<FarmDetailRoute>().farmId

    private val _state = MutableStateFlow(FarmDetailUiState())
    val state: StateFlow<FarmDetailUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    /** Called every time the screen is shown, so it also picks up changes made in the forms. */
    fun load()
    {
        val hasData = _state.value.content is UiState.Success
        if(! hasData) _state.update { it.copy(content = UiState.Loading) }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val farm = async { farmRepository.getFarm(farmId) }
            val plots = async { farmRepository.getPlots(farmId) }
            val result = combine(farm.await(), plots.await())
            // Keep showing the known farm when only the refresh failed
            if(result is ApiResult.Success || ! hasData) _state.update { it.copy(content = result.toUiState()) }
        }
    }

    fun delete()
    {
        if(_state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true, deleteError = null) }
        viewModelScope.launch {
            farmRepository.deleteFarm(farmId)
                .onSuccess { _state.update { it.copy(isDeleted = true) } }
                .onFailure { failure -> _state.update { it.copy(isDeleting = false, deleteError = failure.toUiText()) } }
        }
    }

    private fun combine(farm: ApiResult<Farm>, plots: ApiResult<List<Plot>>): ApiResult<FarmWithPlots> = when(farm)
    {
        is ApiResult.Success      -> plots.map { FarmWithPlots(farm.data, it) }
        is ApiResult.Error        -> farm
        is ApiResult.NetworkError -> farm
    }
}
