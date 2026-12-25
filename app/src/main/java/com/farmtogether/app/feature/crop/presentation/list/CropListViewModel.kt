package com.farmtogether.app.feature.crop.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.feature.crop.domain.model.Planting
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import com.farmtogether.app.feature.farm.domain.model.Plot
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlotWithCrops(val plot: Plot, val plantings: List<Planting>)

/** A plot with the crops that grow or grew on it. */
@HiltViewModel
class CropListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val farmRepository: FarmRepository,
    private val cropRepository: CropRepository,
): ViewModel()
{
    /** Arguments of CropListRoute. */
    private val farmId: String = checkNotNull(savedStateHandle["farmId"])
    private val plotId: String = checkNotNull(savedStateHandle["plotId"])

    private val _state = MutableStateFlow<UiState<PlotWithCrops>>(UiState.Loading)
    val state: StateFlow<UiState<PlotWithCrops>> = _state.asStateFlow()

    private var loadJob: Job? = null

    /** Called every time the screen is shown, so it also picks up changes made on other screens. */
    fun load()
    {
        val hasData = _state.value is UiState.Success
        if(! hasData) _state.value = UiState.Loading
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = loadContent()
            // Keep showing what is there when only the refresh failed
            if(result is ApiResult.Success || ! hasData) _state.value = result.toUiState()
        }
    }

    private suspend fun loadContent(): ApiResult<PlotWithCrops> = coroutineScope {
        val plot = async { farmRepository.getPlot(plotId) }
        val plantings = async { cropRepository.getPlantings(farmId, plotId) }
        plot.await().andThen { found ->
            // What grows now comes first
            plantings.await().andThen { all -> ApiResult.Success(PlotWithCrops(found, all.sortedBy { it.status })) }
        }
    }
}
