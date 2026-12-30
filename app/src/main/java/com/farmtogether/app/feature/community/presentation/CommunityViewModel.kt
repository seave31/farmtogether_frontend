package com.farmtogether.app.feature.community.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.andThen
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.community.domain.model.QuestionPage
import com.farmtogether.app.feature.community.domain.model.QuestionQuery
import com.farmtogether.app.feature.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Time to finish typing before a search is sent. */
private const val SEARCH_DELAY_MS = 400L
private const val PAGE_SIZE = 20

/** The most questions the backend sends at once. */
private const val MAX_PAGE_SIZE = 100

enum class QuestionFilter { ALL, OPEN, MINE }

data class CommunityUiState(
    val search: String = "",
    val filter: QuestionFilter = QuestionFilter.ALL,
    /** Only questions with this tag, when set. */
    val tag: String? = null,
    /** Popular tags to choose from. */
    val tags: List<String> = emptyList(),
    val content: UiState<QuestionPage> = UiState.Loading,
    val isLoadingMore: Boolean = false,
    val loadMoreError: UiText? = null,
)

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val communityRepository: CommunityRepository,
    private val authRepository: AuthRepository,
): ViewModel()
{
    private val _state = MutableStateFlow(CommunityUiState())
    val state: StateFlow<CommunityUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var loadMoreJob: Job? = null

    fun onSearchChange(text: String) = show(SEARCH_DELAY_MS) { it.copy(search = text) }
    fun onFilterChange(filter: QuestionFilter) = show { it.copy(filter = filter) }

    /** Choosing the same tag again shows all of them. */
    fun onTagClick(tag: String) = show { it.copy(tag = if(it.tag == tag) null else tag) }

    private fun show(delayMs: Long = 0, change: (CommunityUiState) -> CommunityUiState)
    {
        val changed = change(_state.value)
        if(changed == _state.value) return
        _state.value = changed.copy(content = UiState.Loading)
        load(delayMs)
    }

    /** Called every time the screen is shown, so it also picks up changes made on other screens. */
    fun load() = load(delayMs = 0)

    private fun load(delayMs: Long)
    {
        val shown = (_state.value.content as? UiState.Success)?.data
        if(shown == null) _state.update { it.copy(content = UiState.Loading) }
        loadMoreJob?.cancel()
        loadJob?.cancel()
        _state.update { it.copy(isLoadingMore = false, loadMoreError = null) }
        loadJob = viewModelScope.launch {
            delay(delayMs)
            launch { communityRepository.getTags().onSuccess { tags -> _state.update { it.copy(tags = tags) } } }
            // As many as are shown now, so that the list doesn't jump when coming back from a question
            val limit = (shown?.questions?.size ?: 0).coerceIn(PAGE_SIZE, MAX_PAGE_SIZE)
            val result = getQuestions(cursor = null, limit)
            if(result is ApiResult.Success || shown == null) _state.update { it.copy(content = result.toUiState()) }
        }
    }

    private suspend fun getQuestions(cursor: String?, limit: Int): ApiResult<QuestionPage>
    {
        val state = _state.value
        val query = QuestionQuery(state.search, state.tag, onlyOpen = state.filter == QuestionFilter.OPEN)
        if(state.filter != QuestionFilter.MINE) return communityRepository.getQuestions(query, cursor, limit)

        val user = authRepository.currentUser.value?.let { ApiResult.Success(it) } ?: authRepository.refreshUser()
        return user.andThen { communityRepository.getQuestions(query.copy(authorId = it.id), cursor, limit) }
    }

    fun loadMore()
    {
        val state = _state.value
        val content = (state.content as? UiState.Success)?.data ?: return
        val cursor = content.nextCursor ?: return
        // A refresh starts again from the first page
        if(state.isLoadingMore || loadJob?.isActive == true) return

        _state.update { it.copy(isLoadingMore = true, loadMoreError = null) }
        loadMoreJob = viewModelScope.launch {
            getQuestions(cursor, PAGE_SIZE)
                .onSuccess { page ->
                    val longer = QuestionPage(content.questions + page.questions, page.nextCursor)
                    _state.update { it.copy(content = UiState.Success(longer), isLoadingMore = false) }
                }
                .onFailure { failure ->
                    _state.update { it.copy(isLoadingMore = false, loadMoreError = failure.toUiText()) }
                }
        }
    }
}
