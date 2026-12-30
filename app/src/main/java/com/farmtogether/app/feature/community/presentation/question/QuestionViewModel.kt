package com.farmtogether.app.feature.community.presentation.question

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.onFailure
import com.farmtogether.app.core.network.onSuccess
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.toUiState
import com.farmtogether.app.core.util.toUiText
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.community.domain.model.Question
import com.farmtogether.app.feature.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuestionUiState(
    val content: UiState<Question> = UiState.Loading,
    /** The signed-in user, to know which posts are their own; null until loaded. */
    val userId: String? = null,
    /** A vote or another action is being saved. */
    val isBusy: Boolean = false,
    /** Why the last action failed, until it was shown. */
    val actionError: UiText? = null,
    val isDeleted: Boolean = false,
)

/** One question with its answers. */
@HiltViewModel
class QuestionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val communityRepository: CommunityRepository,
    private val authRepository: AuthRepository,
): ViewModel()
{
    /** Argument of QuestionRoute. */
    private val questionId: String = checkNotNull(savedStateHandle["questionId"])

    private val _state = MutableStateFlow(QuestionUiState())
    val state: StateFlow<QuestionUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init
    {
        viewModelScope.launch {
            authRepository.currentUser.collect { user -> _state.update { it.copy(userId = user?.id) } }
        }
    }

    /** Called every time the screen is shown, so it also picks up changes made in the forms. */
    fun load()
    {
        if(authRepository.currentUser.value == null) viewModelScope.launch { authRepository.refreshUser() }

        val hasData = _state.value.content is UiState.Success
        if(! hasData) _state.update { it.copy(content = UiState.Loading) }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = communityRepository.getQuestion(questionId)
            if(result is ApiResult.Success || ! hasData) _state.update { it.copy(content = result.toUiState()) }
        }
    }

    fun voteQuestion(value: Int) = act({ communityRepository.voteQuestion(questionId, value) }) { vote ->
        change { it.copy(score = vote.score, myVote = vote.myVote) }
    }

    fun voteAnswer(answerId: String, value: Int) = act({ communityRepository.voteAnswer(answerId, value) }) { vote ->
        change { question ->
            question.copy(
                answers = question.answers.map {
                    if(it.id == answerId) it.copy(score = vote.score, myVote = vote.myVote) else it
                }
            )
        }
    }

    /** Loads the question again, because the accepted answer moves to the top. */
    fun setAccepted(answerId: String, isAccepted: Boolean) =
        act({ communityRepository.setAccepted(answerId, isAccepted) }) { load() }

    fun setClosed(isClosed: Boolean) =
        act({ communityRepository.setClosed(questionId, isClosed) }) { question -> change { question } }

    fun delete() = act({ communityRepository.deleteQuestion(questionId) }) { _state.update { it.copy(isDeleted = true) } }

    fun onActionErrorShown() = _state.update { it.copy(actionError = null) }

    private fun change(change: (Question) -> Question) = _state.update { state ->
        val content = state.content
        if(content is UiState.Success) state.copy(content = UiState.Success(change(content.data))) else state
    }

    private fun <T> act(call: suspend () -> ApiResult<T>, onDone: (T) -> Unit)
    {
        if(_state.value.isBusy) return
        // An answer that is still on its way would show the state from before this action
        loadJob?.cancel()
        _state.update { it.copy(isBusy = true, actionError = null) }
        viewModelScope.launch {
            val result = call()
            _state.update { it.copy(isBusy = false) }
            result
                .onSuccess { onDone(it) }
                .onFailure { failure -> _state.update { it.copy(actionError = failure.toUiText()) } }
        }
    }
}
