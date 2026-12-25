package com.farmtogether.app.feature.money.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.map
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.Month
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.money.domain.model.TransactionType
import com.farmtogether.app.feature.money.domain.repository.MoneyRepository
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

@HiltViewModel
class MoneyViewModel @Inject constructor(
    private val farmRepository: FarmRepository,
    private val moneyRepository: MoneyRepository,
): ViewModel()
{
    private val _state = MutableStateFlow(MoneyUiState())
    val state: StateFlow<MoneyUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var loadMoreJob: Job? = null

    fun onFarmChange(farmId: String) = show { it.copy(farmId = farmId) }
    fun onMonthChange(months: Int) = show { it.copy(month = minOf(it.month.plus(months), Month.current())) }
    fun onFilterChange(filter: TransactionType?) = show { it.copy(filter = filter) }

    private fun show(change: (MoneyUiState) -> MoneyUiState)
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
        loadMoreJob?.cancel()
        loadJob?.cancel()
        _state.update { it.copy(isLoadingMore = false, loadMoreError = null) }
        loadJob = viewModelScope.launch {
            val result = loadContent()
            // Keep showing what is there when only the refresh failed
            if(result is ApiResult.Success || ! hasData) _state.update { it.copy(content = result.toUiState()) }
        }
    }

    private suspend fun loadContent(): ApiResult<MoneyContent>
    {
        val farms = when(val result = farmRepository.getFarms())
        {
            is ApiResult.Success      -> result.data
            is ApiResult.Error        -> return result
            is ApiResult.NetworkError -> return result
        }
        // The chosen farm may have been deleted in the meantime
        val farmId = (farms.find { it.id == _state.value.farmId } ?: farms.firstOrNull())?.id
        _state.update { it.copy(farms = farms, farmId = farmId) }
        if(farmId == null) return ApiResult.Success(MoneyContent())

        val (month, filter) = _state.value.let { it.month to it.filter }
        return coroutineScope {
            val totals = async { moneyRepository.getTotals(farmId, month.firstDay, month.lastDay) }
            val page = async { moneyRepository.getTransactions(farmId, month.firstDay, month.lastDay, filter) }
            val transactions = page.await()
            when(val result = totals.await())
            {
                is ApiResult.Success      -> transactions.map { MoneyContent(result.data, it.transactions, it.nextCursor) }
                is ApiResult.Error        -> result
                is ApiResult.NetworkError -> result
            }
        }
    }

    fun loadMore()
    {
        val state = _state.value
        val content = (state.content as? UiState.Success)?.data ?: return
        val farmId = state.farmId ?: return
        val cursor = content.nextCursor ?: return
        // A refresh starts again from the first page
        if(state.isLoadingMore || loadJob?.isActive == true) return

        _state.update { it.copy(isLoadingMore = true, loadMoreError = null) }
        loadMoreJob = viewModelScope.launch {
            moneyRepository.getTransactions(farmId, state.month.firstDay, state.month.lastDay, state.filter, cursor)
                .onSuccess { page ->
                    val longer = content.copy(
                        transactions = content.transactions + page.transactions,
                        nextCursor = page.nextCursor,
                    )
                    _state.update { it.copy(content = UiState.Success(longer), isLoadingMore = false) }
                }
                .onFailure { failure ->
                    _state.update { it.copy(isLoadingMore = false, loadMoreError = failure.toUiText()) }
                }
        }
    }
}
