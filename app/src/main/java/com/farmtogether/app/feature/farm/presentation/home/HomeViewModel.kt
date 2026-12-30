package com.farmtogether.app.feature.farm.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.network.combined
import com.farmtogether.app.core.util.Month
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.feature.auth.domain.model.User
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.community.domain.model.QuestionQuery
import com.farmtogether.app.feature.community.domain.model.QuestionSummary
import com.farmtogether.app.feature.community.domain.repository.CommunityRepository
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import com.farmtogether.app.feature.livestock.presentation.CARE_DAYS
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.domain.model.sumByCurrency
import com.farmtogether.app.feature.money.domain.repository.MoneyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val LATEST_QUESTIONS = 2

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val farmRepository: FarmRepository,
    private val moneyRepository: MoneyRepository,
    private val livestockRepository: LivestockRepository,
    private val communityRepository: CommunityRepository,
): ViewModel()
{
    /** For the greeting; null until loaded. */
    val user: StateFlow<User?> = authRepository.currentUser

    private val _totals = MutableStateFlow<UiState<List<MoneyTotals>>>(UiState.Loading)
    private val _questions = MutableStateFlow<UiState<List<QuestionSummary>>>(UiState.Loading)
    private val _care = MutableStateFlow<UiState<List<DueCare>>>(UiState.Loading)

    /** This month's money on all farms together. */
    val totals: StateFlow<UiState<List<MoneyTotals>>> = _totals.asStateFlow()

    /** Care that is due soon on any farm, soonest first. */
    val care: StateFlow<UiState<List<DueCare>>> = _care.asStateFlow()

    /** The newest questions in the community. */
    val questions: StateFlow<UiState<List<QuestionSummary>>> = _questions.asStateFlow()

    private var loadJob: Job? = null

    /** Called every time the screen is shown, so it also picks up changes made on other screens. */
    fun load()
    {
        // Already known right after login; after an app restart it has to be fetched
        if(user.value == null) viewModelScope.launch { authRepository.refreshUser() }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _totals.showLoading()
            _care.showLoading()
            _questions.showLoading()
            launch {
                _questions.show(
                    communityRepository.getQuestions(QuestionQuery(), limit = LATEST_QUESTIONS)
                        .andThen { ApiResult.Success(it.questions) }
                )
            }
            val farms = farmRepository.getFarms()
            val month = Month.current()
            launch {
                _totals.show(
                    farms.forEachFarm { moneyRepository.getTotals(it, month.firstDay, month.lastDay) }
                        .andThen { ApiResult.Success(it.sumByCurrency()) }
                )
            }
            launch {
                _care.show(
                    farms.forEachFarm { livestockRepository.getDueCare(it, CARE_DAYS) }
                        .andThen { care -> ApiResult.Success(care.sortedBy { it.dueOn }) }
                )
            }
        }
    }

    private suspend fun <T> ApiResult<List<Farm>>.forEachFarm(
        call: suspend (farmId: String) -> ApiResult<List<T>>,
    ): ApiResult<List<T>> = andThen { farms ->
        coroutineScope { farms.map { farm -> async { call(farm.id) } }.awaitAll() }.combined()
    }

    private fun <T> MutableStateFlow<UiState<T>>.showLoading()
    {
        if(value !is UiState.Success) value = UiState.Loading
    }

    /** Keeps the known data when only the refresh failed. */
    private fun <T> MutableStateFlow<UiState<T>>.show(result: ApiResult<T>)
    {
        if(result is ApiResult.Success || value !is UiState.Success) value = result.toUiState()
    }
}
