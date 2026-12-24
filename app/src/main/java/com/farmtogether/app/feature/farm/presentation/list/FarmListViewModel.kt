package com.farmtogether.app.feature.farm.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FarmListViewModel @Inject constructor(
    private val farmRepository: FarmRepository,
): ViewModel()
{
    private val _state = MutableStateFlow<UiState<List<Farm>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Farm>>> = _state.asStateFlow()

    private var loadJob: Job? = null

    /** Called every time the screen is shown, so it also picks up changes made on other screens. */
    fun load()
    {
        val hasData = _state.value is UiState.Success
        if(! hasData) _state.value = UiState.Loading
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = farmRepository.getFarms()
            // Keep showing the known list when only the refresh failed
            if(result is ApiResult.Success || ! hasData) _state.value = result.toUiState()
        }
    }
}
